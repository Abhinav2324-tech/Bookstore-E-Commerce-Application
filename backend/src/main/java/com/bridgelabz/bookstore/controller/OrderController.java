package com.bridgelabz.bookstore.controller;

import com.bridgelabz.bookstore.model.OrderStatus;
import com.bridgelabz.bookstore.service.OrderService;
import com.bridgelabz.bookstore.service.OrderService.OrderPage;
import com.bridgelabz.bookstore.service.OrderService.OrderView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes customer checkout and order history plus administrator fulfillment updates.
 * The customer ID always comes from the verified token subject.
 * Customer routes are protected by USER role and admin queue routes by ADMIN role.
 * Checkout snapshots current prices and the selected or default shipping address.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderView place(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PlaceOrderRequest request) {
        // Omitted addressId selects the customer's saved default address.
        return orders.place(userId(jwt), request.addressId());
    }

    @GetMapping
    public OrderPage history(@AuthenticationPrincipal Jwt jwt,
                             @RequestParam(defaultValue = "0") @Min(0) int page,
                             @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        // Return only the signed-in customer's paginated order history.
        return orders.history(userId(jwt), page, size);
    }

    @GetMapping("/all")
    public OrderPage all(@RequestParam(defaultValue = "0") @Min(0) int page,
                         @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        // SecurityConfig grants this administration queue only to signed admin tokens.
        return orders.all(page, size);
    }

    @GetMapping("/{id}")
    public OrderView find(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        // An order belonging to another account is reported as missing.
        return orders.find(userId(jwt), id);
    }

    @PostMapping("/{id}/cancel")
    public OrderView cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        // Customers can cancel only their own pending order.
        return orders.cancel(userId(jwt), id);
    }

    @PutMapping("/{id}/status")
    public OrderView updateStatus(@PathVariable long id, @Valid @RequestBody UpdateStatusRequest request) {
        // The route's ADMIN role rule protects all order status changes.
        return orders.updateStatus(id, request.status());
    }

    private static long userId(Jwt jwt) {
        return Long.parseLong(jwt.getSubject());
    }

    public record PlaceOrderRequest(@Positive Long addressId) {}
    public record UpdateStatusRequest(@NotNull OrderStatus status) {}
}
