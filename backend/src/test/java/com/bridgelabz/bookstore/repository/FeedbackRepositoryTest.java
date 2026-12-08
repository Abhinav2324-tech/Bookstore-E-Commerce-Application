package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link FeedbackRepository} computes the average for one book.
 * Persist two ratings and check that another product has a separate aggregate.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FeedbackRepositoryTest {
    @Autowired private FeedbackRepository repository;
    @Autowired private UserRepository users;

    @Test
    void computesTheAverageForOneBook() throws Exception {
        // Persist two ratings and check that another product has a separate aggregate.
        long first = users.saveAndFlush(new BookstoreUser("Reader", "feedback-one@example.com", "hash")).getId();
        long second = users.saveAndFlush(new BookstoreUser("Reader", "feedback-two@example.com", "hash")).getId();
        repository.insert(first, "fixture-book", 2, "Good");
        repository.insert(second, "fixture-book", 5, "Great");
        var rating = repository.rating("fixture-book");
        assertEquals(2, rating.count());
        assertEquals(0, new BigDecimal("3.50").compareTo(rating.average()));
        assertEquals(0, repository.rating("other-book").count());
    }
}
