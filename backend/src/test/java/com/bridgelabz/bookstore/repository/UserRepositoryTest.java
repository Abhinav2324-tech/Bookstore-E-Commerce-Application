package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link UserRepository} loads an account by its unique email.
 * Persist a short-lived account and compare the generated identity returned by the email query.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {
    @Autowired private UserRepository repository;

    @Test
    void loadsAnAccountByItsUniqueEmail() throws Exception {
        // Persist a short-lived account and compare the generated identity returned by the email query.
        var saved = repository.saveAndFlush(new BookstoreUser("Reader", "repository-fixture@example.com", "hash"));
        assertEquals(saved.getId(), repository.findByEmail(saved.getEmail()).orElseThrow().getId());
        assertTrue(repository.findByEmail("missing-fixture@example.com").isEmpty());
    }
}
