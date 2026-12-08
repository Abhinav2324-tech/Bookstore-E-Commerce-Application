-- Store submitted customer orders with a shipping address snapshot and status.
-- Order items retain checkout-time titles, prices, and quantities for order history.
-- Foreign keys remove dependent order data when the account is permanently removed.
-- Inventory changes and order creation are committed in one service transaction.
CREATE TABLE customer_orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    total DECIMAL(14, 2) NOT NULL CHECK (total >= 0),
    shipping_label VARCHAR(60) NOT NULL,
    shipping_recipient_name VARCHAR(100) NOT NULL,
    shipping_phone_number VARCHAR(20) NOT NULL,
    shipping_address_line1 VARCHAR(200) NOT NULL,
    shipping_address_line2 VARCHAR(200),
    shipping_city VARCHAR(100) NOT NULL,
    shipping_state_or_region VARCHAR(100) NOT NULL,
    shipping_postal_code VARCHAR(20) NOT NULL,
    shipping_country VARCHAR(100) NOT NULL,
    shipping_delivery_instructions VARCHAR(300),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_customer_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX ix_customer_orders_user_created ON customer_orders (user_id, created_at, id);
CREATE INDEX ix_customer_orders_status_created ON customer_orders (status, created_at, id);

CREATE TABLE customer_order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    unit_price DECIMAL(14, 2) NOT NULL CHECK (unit_price >= 0),
    quantity INTEGER NOT NULL CHECK (quantity > 0),
    line_total DECIMAL(14, 2) NOT NULL CHECK (line_total >= 0),
    CONSTRAINT fk_customer_order_items_order FOREIGN KEY (order_id) REFERENCES customer_orders(id) ON DELETE CASCADE
);

CREATE INDEX ix_customer_order_items_order ON customer_order_items (order_id, id);
