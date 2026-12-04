package com.bridgelabz.bookstore.config;

import com.bridgelabz.bookstore.service.CatalogLookup;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Supplies the storefront's sample books to the REST API in demo mode.
 * Each entry has a stable ID, a title, a price in rupees, and stock.
 * The normal application uses the catalog team's adapter once it is available.
 * These records are kept separate from the bookstore's persistent product data.
 */
@Component
@Profile("demo")
public class DemoCatalog implements CatalogLookup {
    private final Map<String, Book> books = Map.of(
            "ink-and-tide", new Book("ink-and-tide", "Ink and Tide", new BigDecimal("549.00"), 8),
            "the-field-notes", new Book("the-field-notes", "The Field Notes", new BigDecimal("429.00"), 5),
            "the-late-train", new Book("the-late-train", "The Late Train", new BigDecimal("479.00"), 6),
            "making-room", new Book("making-room", "Making Room", new BigDecimal("599.00"), 4),
            "a-map-of-rain", new Book("a-map-of-rain", "A Map of Rain", new BigDecimal("499.00"), 3),
            "quiet-orbits", new Book("quiet-orbits", "Quiet Orbits", new BigDecimal("649.00"), 2));

    @Override
    public Optional<Book> find(String productId) {
        // An ID outside the fixture set behaves like a missing production product.
        return Optional.ofNullable(books.get(productId));
    }
}
