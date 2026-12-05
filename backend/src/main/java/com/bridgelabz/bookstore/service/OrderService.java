package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.model.Book;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.CustomerAddress;
import com.bridgelabz.bookstore.model.CustomerOrder;
import com.bridgelabz.bookstore.model.CustomerOrderItem;
import com.bridgelabz.bookstore.model.OrderStatus;
import com.bridgelabz.bookstore.repository.BookRepository;
import com.bridgelabz.bookstore.repository.CartRepository;
import com.bridgelabz.bookstore.repository.CustomerAddressRepository;
import com.bridgelabz.bookstore.repository.CustomerOrderRepository;
import com.bridgelabz.bookstore.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Places orders from persisted carts and manages their fulfillment lifecycle.
 * Checkout locks each inventory row, rechecks stock, and captures current prices.
 * Order creation, stock deduction, and cart clearing share one database transaction.
 * Cancellation restores reserved inventory and status updates follow allowed transitions.
 */
@Service
public class OrderService {
    private final CustomerOrderRepository orders;
    private final CustomerAddressRepository addresses;
    private final UserRepository users;
    private final CartRepository carts;
    private final BookRepository books;

    public OrderService(CustomerOrderRepository orders, CustomerAddressRepository addresses,
                        UserRepository users, CartRepository carts, BookRepository books) {
        this.orders = orders;
        this.addresses = addresses;
        this.users = users;
        this.carts = carts;
        this.books = books;
    }

    @Transactional
    public OrderView place(long userId, Long addressId) {
        BookstoreUser user = lockCustomer(userId);
        List<CartRepository.Line> lines = carts.list(userId);
        if (lines.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The cart is empty.");
        }
        CustomerAddress address = shippingAddress(userId, addressId);
        // CartRepository returns a stable product ID order, reducing competing inventory lock cycles.
        List<LockedLine> checked = lines.stream().map(this::lockAndCheck).toList();
        BigDecimal total = checked.stream().map(LockedLine::lineTotal)
                .reduce(new BigDecimal("0.00"), BigDecimal::add);
        CustomerOrder order = new CustomerOrder(user, address, total);
        checked.forEach(line -> {
            line.book().decreaseStock(line.quantity());
            order.addItem(line.book().getId().toString(), line.book().getTitle(), line.book().getPrice(), line.quantity());
        });
        CustomerOrder saved = orders.saveAndFlush(order);
        carts.clear(userId);
        return OrderView.from(saved);
    }

    @Transactional(readOnly = true)
    public OrderPage history(long userId, int page, int size) {
        // Sort newest first and break equal timestamps by generated order ID.
        var result = orders.findAllByUser_Id(userId,
                PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id").descending())));
        return OrderPage.from(result.map(OrderView::from));
    }

    @Transactional(readOnly = true)
    public OrderPage all(int page, int size) {
        // The same stable ordering serves the administrator's all-customer queue.
        var result = orders.findAll(
                PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id").descending())));
        return OrderPage.from(result.map(OrderView::from));
    }

    @Transactional(readOnly = true)
    public OrderView find(long userId, long orderId) {
        // Include the authenticated owner in the lookup to hide other customers' orders.
        return orders.findByIdAndUser_Id(orderId, userId).map(OrderView::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
    }

    @Transactional
    public OrderView cancel(long userId, long orderId) {
        CustomerOrder order = ownedOrderForUpdate(userId, orderId);
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only pending orders can be cancelled by customers.");
        }
        cancelAndRestock(order);
        return OrderView.from(orders.save(order));
    }

    @Transactional
    public OrderView updateStatus(long orderId, OrderStatus next) {
        CustomerOrder order = orders.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        OrderStatus current = order.getStatus();
        if (current == next) {
            return OrderView.from(order);
        }
        if (!mayTransition(current, next)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Order status cannot move from " + current + " to " + next + ".");
        }
        if (next == OrderStatus.CANCELLED) {
            restock(order);
        }
        order.changeStatus(next);
        return OrderView.from(orders.save(order));
    }

    private BookstoreUser lockCustomer(long userId) {
        // Share a row lock with cart mutations so checkout consumes one consistent cart snapshot.
        return users.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is unavailable."));
    }

    private CustomerAddress shippingAddress(long userId, Long addressId) {
        if (addressId != null) {
            return addresses.findByIdAndUser_Id(addressId, userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Address not found."));
        }
        return addresses.findFirstByUser_IdAndIsDefaultTrue(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Select a saved shipping address before placing an order."));
    }

    private LockedLine lockAndCheck(CartRepository.Line line) {
        long bookId = parseBookId(line.productId());
        Book book = books.findByIdForUpdate(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found."));
        if (line.quantity() > book.getStockQuantity()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The requested quantity exceeds available stock.");
        }
        // Reprice at checkout from the locked current catalog row rather than trust a stale cart quote.
        return new LockedLine(book, line.quantity(), book.getPrice().multiply(BigDecimal.valueOf(line.quantity())));
    }

    private CustomerOrder ownedOrderForUpdate(long userId, long orderId) {
        CustomerOrder order = orders.findByIdForUpdate(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        if (!order.getUser().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found.");
        }
        return order;
    }

    private void cancelAndRestock(CustomerOrder order) {
        restock(order);
        order.changeStatus(OrderStatus.CANCELLED);
    }

    private void restock(CustomerOrder order) {
        // Inventory is returned from saved order quantities, never current cart contents.
        for (CustomerOrderItem item : order.getItems()) {
            Book book = books.findByIdForUpdate(parseBookId(item.getProductId()))
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT,
                            "The ordered book is no longer available for inventory restoration."));
            book.increaseStock(item.getQuantity());
        }
    }

    private static long parseBookId(String productId) {
        try {
            return Long.parseLong(productId);
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found.");
        }
    }

    private static boolean mayTransition(OrderStatus current, OrderStatus next) {
        // Fulfillment proceeds forward; cancellation is permitted before shipment only.
        return switch (current) {
            case PENDING -> next == OrderStatus.PROCESSING || next == OrderStatus.CANCELLED;
            case PROCESSING -> next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED;
            case SHIPPED -> next == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

    private record LockedLine(Book book, int quantity, BigDecimal lineTotal) {}

    public record OrderItemView(String productId, String title, BigDecimal unitPrice, int quantity,
                                BigDecimal lineTotal) {
        static OrderItemView from(CustomerOrderItem item) {
            return new OrderItemView(item.getProductId(), item.getTitle(), item.getUnitPrice(),
                    item.getQuantity(), item.getLineTotal());
        }
    }

    public record ShippingAddress(String label, String recipientName, String phoneNumber, String addressLine1,
                                  String addressLine2, String city, String stateOrRegion, String postalCode,
                                  String country, String deliveryInstructions) {
        static ShippingAddress from(CustomerOrder order) {
            return new ShippingAddress(order.getShippingLabel(), order.getShippingRecipientName(),
                    order.getShippingPhoneNumber(), order.getShippingAddressLine1(), order.getShippingAddressLine2(),
                    order.getShippingCity(), order.getShippingStateOrRegion(), order.getShippingPostalCode(),
                    order.getShippingCountry(), order.getShippingDeliveryInstructions());
        }
    }

    public record OrderView(long id, long customerId, OrderStatus status, BigDecimal total,
                            ShippingAddress shippingAddress, List<OrderItemView> items,
                            java.time.LocalDateTime createdAt, java.time.LocalDateTime updatedAt) {
        static OrderView from(CustomerOrder order) {
            return new OrderView(order.getId(), order.getUser().getId(), order.getStatus(), order.getTotal(),
                    ShippingAddress.from(order), order.getItems().stream().map(OrderItemView::from).toList(),
                    order.getCreatedAt(), order.getUpdatedAt());
        }
    }

    public record OrderPage(List<OrderView> content, int page, int size, long totalElements, int totalPages) {
        static OrderPage from(org.springframework.data.domain.Page<OrderView> page) {
            return new OrderPage(page.getContent(), page.getNumber(), page.getSize(),
                    page.getTotalElements(), page.getTotalPages());
        }
    }
}
