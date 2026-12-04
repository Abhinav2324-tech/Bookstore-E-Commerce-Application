-- Stores one cart line for a customer's selected book.
-- The user relationship allows dependent rows to be cleaned up with the account.
-- The captured price is used to calculate the displayed subtotal.
-- The catalog adapter validates book identifiers and reports stock.
CREATE TABLE cart_items (
    user_id BIGINT NOT NULL,
    product_id VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    unit_price DECIMAL(14, 2) NOT NULL CHECK (unit_price >= 0),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    PRIMARY KEY (user_id, product_id),
    CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
