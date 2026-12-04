package com.bridgelabz.bookstore.repository;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Stores each customer's saved book references and display titles.
 * The table has one unique row per customer and book.
 * Queries always include the account ID to keep wishlists separate.
 * Titles let the API display saved entries while the catalog is unavailable.
 */
@Repository
public class WishlistRepository {
    private final JdbcClient sql;

    public WishlistRepository(JdbcClient sql) {
        this.sql = sql;
    }

    public List<SavedBook> list(long userId) {
        // Read the latest saved books first with a stable secondary ordering.
        return sql.sql("""
                SELECT product_id, title FROM wishlist_items
                WHERE user_id = ? ORDER BY created_at DESC, product_id
                """).param(userId).query(SavedBook.class).list();
    }

    public void insert(long userId, SavedBook book) {
        // The composite key rejects duplicates, including concurrent saves.
        sql.sql("INSERT INTO wishlist_items (user_id, product_id, title) VALUES (?, ?, ?)")
                .params(userId, book.productId(), book.title()).update();
    }

    public void remove(long userId, String productId) {
        sql.sql("DELETE FROM wishlist_items WHERE user_id = ? AND product_id = ?").params(userId, productId).update();
    }

    public record SavedBook(String productId, String title) {}
}
