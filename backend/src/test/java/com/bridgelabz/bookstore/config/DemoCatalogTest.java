package com.bridgelabz.bookstore.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link DemoCatalog} supplies fixture stock and rejects unknown product.
 * Compare a known demo item with an ID outside the fixture catalog.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class DemoCatalogTest {
    @Test
    void suppliesFixtureStockAndRejectsUnknownProduct() throws Exception {
        // Compare a known demo item with an ID outside the fixture catalog.
        var catalog = new DemoCatalog();
        var book = catalog.find("ink-and-tide").orElseThrow();
        assertEquals("Ink and Tide", book.title());
        assertTrue(book.availableStock() > 0);
        assertTrue(catalog.find("unknown-fixture").isEmpty());
    }
}
