package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link DatabaseCatalogLookup} rejects non numeric product ids.
 * Use an identifier that cannot belong to the database catalog.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class DatabaseCatalogLookupTest {
    @Autowired private DatabaseCatalogLookup lookup;

    @Test
    void rejectsNonNumericProductIds() throws Exception {
        // Use an identifier that cannot belong to the database catalog.
        assertTrue(lookup.find("not-a-book-id").isEmpty());
    }
}
