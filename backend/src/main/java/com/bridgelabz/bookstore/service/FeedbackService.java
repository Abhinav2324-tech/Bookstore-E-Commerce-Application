package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.repository.FeedbackRepository;
import com.bridgelabz.bookstore.repository.FeedbackRepository.Rating;
import com.bridgelabz.bookstore.repository.FeedbackRepository.Review;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Implements customer reviews, rating summaries, and administrative moderation.
 * Only the original customer can edit a review.
 * Customers can delete their own reviews, and administrators can remove any.
 * Public reads show published reviews for a catalog book.
 */
@Service
public class FeedbackService {
    private final FeedbackRepository feedback;
    private final CatalogProducts products;

    public FeedbackService(FeedbackRepository feedback, CatalogProducts products) {
        this.feedback = feedback;
        this.products = products;
    }

    @Transactional
    public Review create(long owner, String product, int rating, String comment) {
        products.require(product);
        try {
            // Store the review only when this account has no existing entry for the book.
            feedback.insert(owner, product, rating, comment.strip());
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You have already reviewed this book.");
        }
        return feedback.find(owner, product).orElseThrow();
    }

    @Transactional
    public Review update(long id, long owner, int rating, String comment) {
        // An update to someone else's review is treated like a missing editable review.
        if (!feedback.update(id, owner, rating, comment.strip())) {
            throw missingReview();
        }
        return feedback.find(id).orElseThrow(FeedbackService::missingReview);
    }

    /**
     * Records the star selected by the current customer.
     * The first selection creates a rating without a written comment.
     * A later selection updates the existing row, preserving any review.
     * The database uniqueness rule also handles concurrent first selections.
     */
    @Transactional
    public Review rate(long owner, String product, int rating) {
        products.require(product);
        try {
            feedback.insert(owner, product, rating, "");
        } catch (DuplicateKeyException duplicate) {
            // Update the row already recorded for this customer, including under retries.
            feedback.updateRating(owner, product, rating);
        }
        return feedback.find(owner, product).orElseThrow(FeedbackService::missingReview);
    }

    public Review ownReview(long owner, String product) {
        // Find the customer's rating independently of the public review page.
        products.require(product);
        return feedback.find(owner, product).orElseThrow(FeedbackService::missingReview);
    }

    public void remove(long id, long owner, boolean admin) {
        // The controller derives admin status from the verified token role.
        boolean removed = admin ? feedback.removeAsAdmin(id) : feedback.remove(id, owner);
        if (!removed) {
            throw missingReview();
        }
    }

    public List<Review> byProduct(String product, int page, int size) {
        products.require(product);
        return feedback.byProduct(product, size, (long) page * size);
    }

    public List<Review> all(int page, int size) {
        return feedback.all(size, (long) page * size);
    }

    public Rating rating(String product) {
        products.require(product);
        return feedback.rating(product);
    }

    private static ResponseStatusException missingReview() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found.");
    }
}
