package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link AdminRepository} returns only matching users for afiltered query.
 * Create a fixture customer and verify a search distinguishes matching and unmatched names.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class AdminRepositoryTest {
    @Autowired private AdminRepository repository;
    @Autowired private UserRepository users;

    @Test
    void returnsOnlyMatchingUsersForAFilteredQuery() throws Exception {
        // Create a fixture customer and verify a search distinguishes matching and unmatched names.
        users.saveAndFlush(new BookstoreUser("RepositoryAdmFixture", "admin-repo@example.com", "hash"));
        assertEquals(1, repository.users("RepositoryAdmFixture", Role.USER, 0, 10).totalElements());
        assertEquals(0, repository.users("NoMatchedFixture", Role.USER, 0, 10).totalElements());
    }
}
