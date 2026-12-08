package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.repository.UserRepository;
import com.bridgelabz.bookstore.repository.WishlistRepository;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link WishlistService} returns the owners saved books.
 * Seed a saved title for one owner and compare results for a different account identifier.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class WishlistServiceTest {
    @Autowired private WishlistService service;
    @Autowired private WishlistRepository repository;
    @Autowired private UserRepository users;

    @Test
    void returnsTheOwnersSavedBooks() throws Exception {
        // Seed a saved title for one owner and compare results for a different account identifier.
        long owner = users.saveAndFlush(new BookstoreUser("Reader", "wishlist-service@example.com", "hash")).getId();
        var title = new WishlistRepository.SavedBook("7", "Fixture");
        repository.insert(owner, title);
        assertEquals(List.of(title), service.list(owner));
        assertTrue(service.list(owner + 100000).isEmpty());
    }
}
