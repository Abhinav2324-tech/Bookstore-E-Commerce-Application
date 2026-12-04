package com.bridgelabz.bookstore.controller;

import com.bridgelabz.bookstore.repository.WishlistRepository.SavedBook;
import com.bridgelabz.bookstore.service.WishlistService;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes wishlist actions for a signed-in bookstore customer.
 * The signed JWT identifies the owner of the wishlist.
 * A book ID selects the item to save or remove.
 * Responses return the customer's current list after a mutation.
 */
@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {
    private final WishlistService wishlists;

    public WishlistController(WishlistService wishlists) {
        this.wishlists = wishlists;
    }

    @GetMapping
    public List<SavedBook> list(@AuthenticationPrincipal Jwt jwt) {
        return wishlists.list(Long.parseLong(jwt.getSubject()));
    }

    @PostMapping("/add/{productId}")
    public List<SavedBook> add(@AuthenticationPrincipal Jwt jwt, @PathVariable String productId) {
        // Resolve the owner from the token and let the service validate the catalog ID.
        return wishlists.add(Long.parseLong(jwt.getSubject()), productId);
    }

    @DeleteMapping("/remove/{productId}")
    public List<SavedBook> remove(@AuthenticationPrincipal Jwt jwt, @PathVariable String productId) {
        return wishlists.remove(Long.parseLong(jwt.getSubject()), productId);
    }
}
