package com.bridgelabz.bookstore.repository;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Detects customer data that still refers to a catalog book.
 * Cart, wishlist, and feedback tables retain product IDs as text values.
 * The catalog delete service uses this check before removing a book.
 * Historical order rows remain safe because they store independent snapshots.
 */
@Repository
public class CatalogReferenceRepository {
    private final JdbcClient sql;

    public CatalogReferenceRepository(JdbcClient sql) {
        this.sql = sql;
    }

    public boolean hasActiveReferences(long bookId) {
        // Keep cart, wishlist, and review records valid by blocking referenced deletions.
        String id = Long.toString(bookId);
        long references = sql.sql("""
                SELECT (SELECT COUNT(*) FROM cart_items WHERE product_id = ?)
                     + (SELECT COUNT(*) FROM wishlist_items WHERE product_id = ?)
                     + (SELECT COUNT(*) FROM feedback WHERE product_id = ?)
                """).params(id, id, id).query(Long.class).single();
        return references > 0;
    }
}
