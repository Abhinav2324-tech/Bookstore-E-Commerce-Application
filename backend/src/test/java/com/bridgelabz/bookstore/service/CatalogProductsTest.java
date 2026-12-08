package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link CatalogProducts} reports temporarily unavailable catalog.
 * Use an empty bean provider to separate an unavailable catalog from a missing book.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class CatalogProductsTest {
    @Test
    void reportsTemporarilyUnavailableCatalog() throws Exception {
        // Use an empty bean provider to separate an unavailable catalog from a missing book.
        var provider = new StaticListableBeanFactory().getBeanProvider(CatalogLookup.class);
        var response = assertThrows(ResponseStatusException.class, () -> new CatalogProducts(provider).require("7"));
        assertEquals(503, response.getStatusCode().value());
    }
}
