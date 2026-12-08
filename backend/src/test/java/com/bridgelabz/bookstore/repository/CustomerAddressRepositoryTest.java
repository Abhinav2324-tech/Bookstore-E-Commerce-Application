package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.CustomerAddress;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link CustomerAddressRepository} finds defaults only for the requested account.
 * Persist an address and check that the order lookup cannot return it for a different owner.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CustomerAddressRepositoryTest {
    @Autowired private CustomerAddressRepository repository;
    @Autowired private UserRepository users;

    @Test
    void findsDefaultsOnlyForTheRequestedAccount() throws Exception {
        // Persist an address and check that the order lookup cannot return it for a different owner.
        var user = users.saveAndFlush(new BookstoreUser("Reader", "address-repo@example.com", "hash"));
        var address = repository.saveAndFlush(new CustomerAddress(user, "Home", "Reader", "1234567890", "1 Main Street",
                    null, "Pune", "Maharashtra", "411001", "India", null, false));
        assertTrue(repository.findByIdAndUser_Id(address.getId(), user.getId()).isPresent());
        assertTrue(repository.findByIdAndUser_Id(address.getId(), user.getId() + 100000).isEmpty());
    }
}
