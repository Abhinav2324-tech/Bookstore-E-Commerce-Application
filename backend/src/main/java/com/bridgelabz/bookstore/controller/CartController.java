package com.bridgelabz.bookstore.controller;

import com.bridgelabz.bookstore.service.CartService;
import com.bridgelabz.bookstore.service.CartService.Cart;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes cart reads and writes for authenticated bookstore customers.
 * The signed token supplies the account ID for every operation.
 * Clients send book IDs and quantities while the server derives prices.
 * Successful operations return the resulting cart with its updated totals.
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService carts;

    public CartController(CartService carts) {
        this.carts = carts;
    }

    @GetMapping
    public Cart view(@AuthenticationPrincipal Jwt jwt) {
        return carts.view(Long.parseLong(jwt.getSubject()));
    }

    @PostMapping("/add")
    public Cart add(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody QuantityRequest request) {
        // Add a quantity to the existing line or create a new one.
        return carts.add(Long.parseLong(jwt.getSubject()), request.productId(), request.quantity());
    }

    @PutMapping("/update")
    public Cart update(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody QuantityRequest request) {
        // Replace the line quantity with the requested value.
        return carts.update(Long.parseLong(jwt.getSubject()), request.productId(), request.quantity());
    }

    @DeleteMapping("/remove/{productId}")
    public Cart remove(@AuthenticationPrincipal Jwt jwt, @PathVariable String productId) {
        return carts.remove(Long.parseLong(jwt.getSubject()), productId);
    }

    @DeleteMapping("/clear")
    public Cart clear(@AuthenticationPrincipal Jwt jwt) {
        return carts.clear(Long.parseLong(jwt.getSubject()));
    }

    public record QuantityRequest(@NotBlank @Size(max = 100) String productId, @Positive int quantity) {}
}
