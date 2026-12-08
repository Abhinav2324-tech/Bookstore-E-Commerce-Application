package com.bridgelabz.bookstore.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Persists reviews and reads public ratings from the database.
 * A customer's ID is paired with the book ID to prevent duplicate reviews.
 * Updates and customer deletions include the review owner in their predicates.
 * Reads join customer display names while keeping account credentials private.
 */
@Repository
public class FeedbackRepository {
    private static final String SELECT = """
            SELECT f.id, f.user_id, u.name, f.product_id, f.rating, f.review_text, f.created_at
            FROM feedback f JOIN users u ON u.id = f.user_id
            """;
    private static final RowMapper<Review> REVIEW = (row, index) -> new Review(
            row.getLong("id"), row.getLong("user_id"), row.getString("name"), row.getString("product_id"),
            row.getInt("rating"), row.getString("review_text"), row.getTimestamp("created_at").toInstant());
    private final JdbcClient sql;

    public FeedbackRepository(JdbcClient sql) {
        this.sql = sql;
    }

    public void insert(long user, String product, int rating, String comment) {
        // The unique key enforces one review per account and book even under concurrent requests.
        sql.sql("INSERT INTO feedback (user_id, product_id, rating, review_text) VALUES (?, ?, ?, ?)")
                .params(user, product, rating, comment).update();
    }

    /**
     * Changes only the owner's selected star count.
     * A comment written before this rating remains intact.
     * The same user and product pair identifies new and existing ratings.
     * The service handles cases where the pair is inserted concurrently.
     */
    public void updateRating(long user, String product, int rating) {
        sql.sql("UPDATE feedback SET rating = ? WHERE user_id = ? AND product_id = ?")
                .params(rating, user, product).update();
    }

    public Optional<Review> find(long user, String product) {
        return sql.sql(SELECT + " WHERE f.user_id = ? AND f.product_id = ?")
                .params(user, product).query(REVIEW).optional();
    }

    public Optional<Review> find(long id) {
        return sql.sql(SELECT + " WHERE f.id = ?").param(id).query(REVIEW).optional();
    }

    public List<Review> byProduct(String product, int size, long offset) {
        // Paginate with a stable order so equally recent reviews stay predictable.
        return sql.sql(SELECT + " WHERE f.product_id = ? AND f.review_text <> '' ORDER BY f.created_at DESC, f.id DESC LIMIT ? OFFSET ?")
                .params(product, size, offset).query(REVIEW).list();
    }

    public List<Review> all(int size, long offset) {
        return sql.sql(SELECT + " ORDER BY f.created_at DESC, f.id DESC LIMIT ? OFFSET ?")
                .params(size, offset).query(REVIEW).list();
    }

    public Rating rating(String product) {
        // The average remains null until the book receives its first review.
        return sql.sql("SELECT COUNT(*) AS total, ROUND(AVG(CAST(rating AS DECIMAL(5, 2))), 2) AS average "
                        + "FROM feedback WHERE product_id = ?").param(product)
                .query((row, index) -> new Rating(row.getLong("total"), row.getBigDecimal("average"))).single();
    }

    public boolean update(long id, long owner, int rating, String comment) {
        return sql.sql("UPDATE feedback SET rating = ?, review_text = ? WHERE id = ? AND user_id = ?")
                .params(rating, comment, id, owner).update() == 1;
    }

    public boolean remove(long id, long owner) {
        return sql.sql("DELETE FROM feedback WHERE id = ? AND user_id = ?").params(id, owner).update() == 1;
    }

    public boolean removeAsAdmin(long id) {
        // Administrators can moderate every existing review.
        return sql.sql("DELETE FROM feedback WHERE id = ?").param(id).update() == 1;
    }

    public record Review(long id, long authorId, String authorName, String productId, int rating,
                         String comment, Instant createdAt) {}

    public record Rating(long count, BigDecimal average) {}
}
