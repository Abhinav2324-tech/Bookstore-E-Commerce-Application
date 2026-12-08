package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.Role;
import com.bridgelabz.bookstore.repository.UserRepository;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link AdminService} rejects role changes for an unknown account.
 * Ensure the role change rejects an unknown user when another user already exists.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdminServiceTest {
    @Autowired private AdminService service;
    @Autowired private UserRepository users;

    @Test
    void rejectsRoleChangesForAnUnknownAccount() throws Exception {
        // Ensure the role change rejects an unknown user when another user already exists.
        users.saveAndFlush(new BookstoreUser("Reader", "admin-service@example.com", "hash"));
        var failure = assertThrows(ResponseStatusException.class, () -> service.changeRole(Long.MAX_VALUE, Role.ADMIN));
        assertEquals(404, failure.getStatusCode().value());
    }
}
