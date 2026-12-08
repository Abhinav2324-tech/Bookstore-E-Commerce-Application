package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link CatalogService} returns not found for an unknown book.
 * Read a missing book and verify that the service returns a public 404.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CatalogServiceTest {
    @Autowired private CatalogService service;

    @Test
    void returnsNotFoundForAnUnknownBook() throws Exception {
        // Read a missing book and verify that the service returns a public 404.
        var notFound = assertThrows(ResponseStatusException.class, () -> service.require(Long.MAX_VALUE));
        assertEquals(404, notFound.getStatusCode().value());
    }
}
