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
 * Verifies that {@link CartRepository} updates only the requested cart line.
 * Store a line for one owner and check that updating its quantity leaves other owners isolated.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CartRepositoryTest {
    @Autowired private CartRepository repository;
    @Autowired private UserRepository users;

    @Test
    void updatesOnlyTheRequestedCartLine() throws Exception {
        // Store a line for one owner and check that updating its quantity leaves other owners isolated.
        long owner = users.saveAndFlush(new BookstoreUser("Reader", "cart-repo@example.com", "hash")).getId();
        repository.insert(owner, new CartRepository.Line("fixture", "Fixture", BigDecimal.TEN, 1));
        repository.updateQuantity(owner, "fixture", 3);
        assertEquals(3, repository.find(owner, "fixture").orElseThrow().quantity());
        assertTrue(repository.find(owner + 100000, "fixture").isEmpty());
    }
}
