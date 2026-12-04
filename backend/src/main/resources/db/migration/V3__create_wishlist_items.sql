-- Stores saved books separately from purchase quantities.
-- Each pair of account and product identifies one wishlist entry.
-- The saved title keeps the entry readable during a catalog outage.
-- Deleting an account removes its saved books.
CREATE TABLE wishlist_items (
    user_id BIGINT NOT NULL,
    product_id VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, product_id),
    CONSTRAINT fk_wishlist_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
