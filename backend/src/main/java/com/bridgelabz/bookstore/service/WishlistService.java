package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.repository.WishlistRepository;
import com.bridgelabz.bookstore.repository.WishlistRepository.SavedBook;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

/**
 * Handles listing, saving, and removing books in a customer's wishlist.
 * The catalog adapter confirms that a book exists before it is saved.
 * Repeating a save leaves the customer with one wishlist entry.
 * Removing a saved reference works independently of catalog availability.
 */
@Service
public class WishlistService {
    private final WishlistRepository wishlists;
    private final CatalogProducts products;

    public WishlistService(WishlistRepository wishlists, CatalogProducts products) {
        this.wishlists = wishlists;
        this.products = products;
    }

    public List<SavedBook> list(long userId) {
        return wishlists.list(userId);
    }

    public List<SavedBook> add(long userId, String productId) {
        var book = products.require(productId);
        try {
            // Use the book title supplied by the server's catalog adapter.
            wishlists.insert(userId, new SavedBook(book.id(), book.title()));
        } catch (DuplicateKeyException alreadySaved) {
            // The customer already has this book saved, so return the existing list.
        }
        return list(userId);
    }

    public List<SavedBook> remove(long userId, String productId) {
        wishlists.remove(userId, productId);
        return list(userId);
    }
}
