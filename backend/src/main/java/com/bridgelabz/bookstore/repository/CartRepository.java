package com.bridgelabz.bookstore.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Persists cart lines and scopes each query to the signed-in customer.
 * A line stores the product identifier, quantity, and its price snapshot.
 * The cart service locks the customer's row while it makes changes.
 * The schema limits each account to one cart line per book.
 */
@Repository
public class CartRepository {
    private final JdbcClient sql;

    public CartRepository(JdbcClient sql) {
        this.sql = sql;
    }

    public void lock(long userId) {
        // Serialize mutations for one customer using their existing account row.
        sql.sql("SELECT id FROM users WHERE id = ? FOR UPDATE").param(userId).query(Long.class).single();
    }

    public List<Line> list(long userId) {
        // Read every line in a stable order for the API response.
        return sql.sql("""
                SELECT product_id, title, unit_price, quantity FROM cart_items
                WHERE user_id = ? ORDER BY product_id
                """).param(userId).query(Line.class).list();
    }

    public Optional<Line> find(long userId, String productId) {
        // Include the owner in the lookup to prevent access to another customer's item.
        return sql.sql("""
                SELECT product_id, title, unit_price, quantity FROM cart_items
                WHERE user_id = ? AND product_id = ?
                """).params(userId, productId).query(Line.class).optional();
    }

    public void insert(long userId, Line line) {
        // Use parameterized values for data obtained from the catalog and account.
        sql.sql("""
                INSERT INTO cart_items (user_id, product_id, title, unit_price, quantity)
                VALUES (?, ?, ?, ?, ?)
                """).params(userId, line.productId(), line.title(), line.unitPrice(), line.quantity()).update();
    }

    public void updateQuantity(long userId, String productId, int quantity) {
        // Preserve the title and price snapshot when only the quantity changes.
        sql.sql("UPDATE cart_items SET quantity = ? WHERE user_id = ? AND product_id = ?")
                .params(quantity, userId, productId).update();
    }

    public void remove(long userId, String productId) {
        // Removing the same item twice leaves the cart in the same state.
        sql.sql("DELETE FROM cart_items WHERE user_id = ? AND product_id = ?").params(userId, productId).update();
    }

    public void clear(long userId) {
        // Limit bulk deletion to the current account's cart.
        sql.sql("DELETE FROM cart_items WHERE user_id = ?").param(userId).update();
    }

    public record Line(String productId, String title, BigDecimal unitPrice, int quantity) {}
}
