package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.repository.UserRepository;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link OrderService} rejects checkout with an empty cart.
 * Create a customer with no cart items and verify that checkout returns a conflict.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class OrderServiceTest {
    @Autowired private OrderService service;
    @Autowired private UserRepository users;

    @Test
    void rejectsCheckoutWithAnEmptyCart() throws Exception {
        // Create a customer with no cart items and verify that checkout returns a conflict.
        long owner = users.saveAndFlush(new BookstoreUser("Reader", "order-service@example.com", "hash")).getId();
        var failure = assertThrows(ResponseStatusException.class, () -> service.place(owner, null));
        assertEquals(409, failure.getStatusCode().value());
        assertTrue(failure.getReason().contains("cart is empty"));
    }
}
