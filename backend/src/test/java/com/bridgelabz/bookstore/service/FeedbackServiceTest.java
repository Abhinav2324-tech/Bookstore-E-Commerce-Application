package com.bridgelabz.bookstore.service;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link FeedbackService} returns not found for an uneditable review.
 * Ask the service to update a review ID that has not been assigned.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FeedbackServiceTest {
    @Autowired private FeedbackService service;

    @Test
    void returnsNotFoundForAnUneditableReview() throws Exception {
        // Ask the service to update a review ID that has not been assigned.
        var failure = assertThrows(ResponseStatusException.class, () -> service.update(Long.MAX_VALUE, 2, 4, "New review"));
        assertEquals(404, failure.getStatusCode().value());
    }
}
