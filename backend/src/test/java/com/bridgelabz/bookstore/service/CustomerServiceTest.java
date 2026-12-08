package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link CustomerService} rejects address reads for missing accounts.
 * Read addresses for a nonexistent account and verify the service requires authentication.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CustomerServiceTest {
    @Autowired private CustomerService service;

    @Test
    void rejectsAddressReadsForMissingAccounts() throws Exception {
        // Read addresses for a nonexistent account and verify the service requires authentication.
        var error = assertThrows(ResponseStatusException.class, () -> service.addresses(Long.MAX_VALUE));
        assertEquals(401, error.getStatusCode().value());
    }
}
