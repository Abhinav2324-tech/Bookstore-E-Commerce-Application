package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link BookRepository} finds details only for known catalog ids.
 * Check that an absent inventory record remains absent through the join used by the storefront.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookRepositoryTest {
    @Autowired private BookRepository repository;

    @Test
    void findsDetailsOnlyForKnownCatalogIds() throws Exception {
        // Check that an absent inventory record remains absent through the join used by the storefront.
        assertTrue(repository.findDetailedById(Long.MAX_VALUE).isEmpty());
    }
}
