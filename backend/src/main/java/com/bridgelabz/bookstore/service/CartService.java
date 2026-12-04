package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.repository.CartRepository;
import com.bridgelabz.bookstore.repository.CartRepository.Line;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Handles customer cart operations and calculates a server-side subtotal.
 * Quantities are checked against the stock reported by the catalog adapter.
 * A cart line keeps its first quoted price until it is removed.
 * Checkout will recheck current inventory and pricing before placing an order.
 */
@Service
public class CartService {
    private final CartRepository carts;
    private final CatalogProducts products;

    public CartService(CartRepository carts, CatalogProducts products) {
        this.carts = carts;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public Cart view(long userId) {
        // Derive totals from persisted quantities and prices using decimal arithmetic.
        List<Line> items = carts.list(userId);
        long itemCount = items.stream().mapToLong(Line::quantity).sum();
        BigDecimal total = items.stream()
                .map(line -> line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())))
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
        return new Cart(items, itemCount, total);
    }

    @Transactional
    public Cart add(long userId, String productId, int quantity) {
        // Lock first so two simultaneous adds can see each other's quantity.
        carts.lock(userId);
        var book = products.require(productId);
        var existing = carts.find(userId, productId);
        long combined = (long) quantity + existing.map(Line::quantity).orElse(0);
        checkStock(combined, book.availableStock());
        if (existing.isPresent()) {
            carts.updateQuantity(userId, productId, (int) combined);
        } else {
            carts.insert(userId, new Line(productId, book.title(), book.price(), quantity));
        }
        return view(userId);
    }

    @Transactional
    public Cart update(long userId, String productId, int quantity) {
        carts.lock(userId);
        // Only change items already present in this customer's cart.
        carts.find(userId, productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found."));
        checkStock(quantity, products.require(productId).availableStock());
        carts.updateQuantity(userId, productId, quantity);
        return view(userId);
    }

    @Transactional
    public Cart remove(long userId, String productId) {
        carts.lock(userId);
        // Removal still works when the book is unavailable from the catalog.
        carts.remove(userId, productId);
        return view(userId);
    }

    @Transactional
    public Cart clear(long userId) {
        carts.lock(userId);
        carts.clear(userId);
        return view(userId);
    }

    private static void checkStock(long requested, int available) {
        // Compare the whole line quantity against current stock before writing it.
        if (requested > available) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The requested quantity exceeds available stock.");
        }
    }

    public record Cart(List<Line> items, long itemCount, BigDecimal total) {}
}
