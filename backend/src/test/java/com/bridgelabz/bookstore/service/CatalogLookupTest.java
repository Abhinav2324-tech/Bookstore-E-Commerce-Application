package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link CatalogLookup} returns stock and price through the lookup contract.
 * Supply a simple adapter and check the fields shared with checkout and wishlist callers.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class CatalogLookupTest {
    @Test
    void returnsStockAndPriceThroughTheLookupContract() throws Exception {
        // Supply a simple adapter and check the fields shared with checkout and wishlist callers.
        var offered = new CatalogLookup.Book("7", "Fixture", BigDecimal.TEN, 4);
        CatalogLookup lookup = id -> offered.id().equals(id) ? Optional.of(offered) : Optional.empty();
        assertEquals(4, lookup.find("7").orElseThrow().availableStock());
        assertEquals(BigDecimal.TEN, lookup.find("7").orElseThrow().price());
        assertTrue(lookup.find("8").isEmpty());
    }
}
