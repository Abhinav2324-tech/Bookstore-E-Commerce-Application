package com.bridgelabz.bookstore.controller;

import com.bridgelabz.bookstore.repository.FeedbackRepository.Rating;
import com.bridgelabz.bookstore.repository.FeedbackRepository.Review;
import com.bridgelabz.bookstore.service.FeedbackService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes public ratings and reviews along with protected write endpoints.
 * Spring validates review text, star ratings, and page sizes before processing.
 * The signed JWT supplies the customer ID and administrator role.
 * The service enforces ownership for editing and deleting reviews.
 */
@RestController
public class FeedbackController {
    private final FeedbackService feedback;

    public FeedbackController(FeedbackService feedback) {
        this.feedback = feedback;
    }

    @PostMapping("/api/feedback")
    @ResponseStatus(HttpStatus.CREATED)
    public Review create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CreateReview request) {
        return feedback.create(Long.parseLong(jwt.getSubject()), request.productId(), request.rating(), request.comment());
    }

    @PutMapping("/api/feedback/{id}")
    public Review update(@AuthenticationPrincipal Jwt jwt, @PathVariable long id, @Valid @RequestBody UpdateReview request) {
        return feedback.update(id, Long.parseLong(jwt.getSubject()), request.rating(), request.comment());
    }

    @DeleteMapping("/api/feedback/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@AuthenticationPrincipal Jwt jwt, Authentication authentication, @PathVariable long id) {
        // Spring resolves current roles from the database for each verified access token.
        boolean admin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
        feedback.remove(id, Long.parseLong(jwt.getSubject()), admin);
    }

    @GetMapping("/api/feedback/product/{id}")
    public List<Review> list(@PathVariable String id, @RequestParam(defaultValue = "0") @Min(0) int page,
                             @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return feedback.byProduct(id, page, size);
    }

    @GetMapping("/api/feedback/product/{id}/rating")
    public Rating rating(@PathVariable String id) {
        return feedback.rating(id);
    }

    @GetMapping("/api/admin/feedback")
    public List<Review> adminList(@RequestParam(defaultValue = "0") @Min(0) int page,
                                  @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return feedback.all(page, size);
    }

    public record CreateReview(@NotBlank @Size(max = 100) String productId, @Min(1) @Max(5) int rating,
                               @NotBlank @Size(max = 1000) String comment) {}

    public record UpdateReview(@Min(1) @Max(5) int rating, @NotBlank @Size(max = 1000) String comment) {}
}
