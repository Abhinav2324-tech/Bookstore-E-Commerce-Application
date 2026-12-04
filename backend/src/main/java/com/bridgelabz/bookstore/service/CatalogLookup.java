package com.bridgelabz.bookstore.service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Defines the book data that independent backend features need from the catalog.
 * A lookup returns the current title, unit price, and sellable quantity.
 * The product identifier is the same one returned by catalog endpoints.
 * The demo implementation lets us verify these features before catalog integration.
 */
public interface CatalogLookup {
    Optional<Book> find(String productId);

    // Give downstream features one read-only view of the catalog's data.
    record Book(String id, String title, BigDecimal price, int availableStock) {}
}
