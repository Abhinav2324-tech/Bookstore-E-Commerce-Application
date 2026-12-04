package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.repository.BookRepository;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Supplies real persisted books to the cart, wishlist, and review features.
 * The generated database ID is the shared product identifier across those APIs.
 * Price and stock values are always read from the current catalog row.
 * The demo profile disables this adapter to avoid competing lookup beans.
 */
@Component
@Profile("!demo")
public class DatabaseCatalogLookup implements CatalogLookup {
    private final BookRepository books;

    public DatabaseCatalogLookup(BookRepository books) {
        this.books = books;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Book> find(String productId) {
        // Reject nonnumeric IDs as missing products rather than leaking a parsing error.
        final long id;
        try {
            id = Long.parseLong(productId);
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
        return books.findById(id).map(book -> new Book(book.getId().toString(), book.getTitle(),
                book.getPrice(), book.getStockQuantity()));
    }
}
