package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link WishlistRepository} removes the saved book for its owner.
 * Persist two saved titles and confirm deletion targets only the matching product.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class WishlistRepositoryTest {
    @Autowired private WishlistRepository repository;
    @Autowired private UserRepository users;

    @Test
    void removesTheSavedBookForItsOwner() throws Exception {
        // Persist two saved titles and confirm deletion targets only the matching product.
        long owner = users.saveAndFlush(new BookstoreUser("Reader", "wishlist-repo@example.com", "hash")).getId();
        repository.insert(owner, new WishlistRepository.SavedBook("one", "First"));
        repository.insert(owner, new WishlistRepository.SavedBook("two", "Second"));
        repository.remove(owner, "one");
        assertEquals(List.of(new WishlistRepository.SavedBook("two", "Second")), repository.list(owner));
    }
}
