-- Creates the user identity table shared by customer-facing modules.
-- Email is unique so a login always resolves to a single account.
-- Password storage is sized for an encoded BCrypt credential.
-- The version column supports optimistic handling of overlapping updates.
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(254) NOT NULL,
    password VARCHAR(60) NOT NULL,
    role VARCHAR(16) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_email UNIQUE (email)
);
