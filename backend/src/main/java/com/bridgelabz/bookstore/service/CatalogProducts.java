package com.bridgelabz.bookstore.service;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Resolves a book through the configured catalog adapter.
 * Cart, wishlist, and reviews share the same lookup behavior.
 * The demo profile supplies sample books for local use and tests.
 * An unavailable catalog and a missing book produce distinct responses.
 */
@Service
public class CatalogProducts {
    private final ObjectProvider<CatalogLookup> adapters;

    public CatalogProducts(ObjectProvider<CatalogLookup> adapters) {
        this.adapters = adapters;
    }

    public CatalogLookup.Book require(String productId) {
        // Resolve the adapter at request time so the backend can start before the catalog is integrated.
        CatalogLookup catalog = adapters.getIfAvailable();
        if (catalog == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "The book catalog is unavailable.");
        }
        // Report a missing book only when an adapter has checked the product ID.
        return catalog.find(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found."));
    }
}
