package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.repository.CartRepository;
import com.bridgelabz.bookstore.repository.UserRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link CartService} totals real quantities and prices.
 * Write two persisted lines and verify the service subtotal combines both quantities.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CartServiceTest {
    @Autowired private CartService service;
    @Autowired private CartRepository carts;
    @Autowired private UserRepository users;

    @Test
    void totalsRealQuantitiesAndPrices() throws Exception {
        // Write two persisted lines and verify the service subtotal combines both quantities.
        long owner = users.saveAndFlush(new BookstoreUser("Reader", "cart-service@example.com", "hash")).getId();
        carts.insert(owner, new CartRepository.Line("1", "First", new BigDecimal("12.50"), 2));
        carts.insert(owner, new CartRepository.Line("2", "Second", new BigDecimal("9.75"), 1));
        var cart = service.view(owner);
        assertEquals(3, cart.itemCount());
        assertEquals(new BigDecimal("34.75"), cart.total());
    }
}
