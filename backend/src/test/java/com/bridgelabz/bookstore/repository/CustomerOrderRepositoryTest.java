package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.CustomerAddress;
import com.bridgelabz.bookstore.model.CustomerOrder;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link CustomerOrderRepository} isolates order history by owner.
 * Persist one order and check that the owner-scoped lookup excludes a different account.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CustomerOrderRepositoryTest {
    @Autowired private CustomerOrderRepository repository;
    @Autowired private UserRepository users;

    @Test
    void isolatesOrderHistoryByOwner() throws Exception {
        // Persist one order and check that the owner-scoped lookup excludes a different account.
        var user = users.saveAndFlush(new BookstoreUser("Reader", "order-repo@example.com", "hash"));
        var order = repository.saveAndFlush(new CustomerOrder(user, new CustomerAddress(user, "Home", "Reader", "1234567890", "1 Main Street",
                    null, "Pune", "Maharashtra", "411001", "India", null, false), BigDecimal.TEN));
        assertTrue(repository.findByIdAndUser_Id(order.getId(), user.getId()).isPresent());
        assertTrue(repository.findByIdAndUser_Id(order.getId(), user.getId() + 100000).isEmpty());
    }
}
