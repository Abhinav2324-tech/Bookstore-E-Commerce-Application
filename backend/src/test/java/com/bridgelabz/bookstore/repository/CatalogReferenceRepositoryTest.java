package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link CatalogReferenceRepository} recognizes aproduct in acustomer cart.
 * Check the active-reference query before and after recording a cart line.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CatalogReferenceRepositoryTest {
    @Autowired private CatalogReferenceRepository references;
    @Autowired private UserRepository users;
    @Autowired private CartRepository carts;

    @Test
    void recognizesAProductInACustomerCart() throws Exception {
        // Check the active-reference query before and after recording a cart line.
        long owner = users.saveAndFlush(new BookstoreUser("Reader", "references-repo@example.com", "hash")).getId();
        long product = Long.MAX_VALUE;
        assertFalse(references.hasActiveReferences(product));
        carts.insert(owner, new CartRepository.Line(Long.toString(product), "Fixture", BigDecimal.TEN, 1));
        assertTrue(references.hasActiveReferences(product));
    }
}
