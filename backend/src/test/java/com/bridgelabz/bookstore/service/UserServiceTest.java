package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.dto.UserPayloads.RegisterRequest;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.repository.UserRepository;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link UserService} rejects duplicate normalized email.
 * Store the normalized address then attempt to register the same one with mixed case.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserServiceTest {
    @Autowired private UserService service;
    @Autowired private UserRepository users;

    @Test
    void rejectsDuplicateNormalizedEmail() throws Exception {
        // Store the normalized address then attempt to register the same one with mixed case.
        users.saveAndFlush(new BookstoreUser("Reader", "duplicate-fixture@example.com", "hash"));
        var request = new RegisterRequest("Reader", " Duplicate-Fixture@EXAMPLE.COM ", "ExamplePassword123");
        var error = assertThrows(ResponseStatusException.class, () -> service.register(request));
        assertEquals(409, error.getStatusCode().value());
    }
}
