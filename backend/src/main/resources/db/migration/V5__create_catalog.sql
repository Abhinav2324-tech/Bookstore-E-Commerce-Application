-- Store the categories and inventory-backed books used by the public catalog.
-- Each book belongs to one category and exposes its generated ID to dependent APIs.
-- ISBN values are unique, while stock and price constraints keep invalid inventory out.
-- The category index supports catalog filtering by category.
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE
);

CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    author VARCHAR(160) NOT NULL,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    price DECIMAL(14, 2) NOT NULL CHECK (price >= 0),
    stock_quantity INTEGER NOT NULL CHECK (stock_quantity >= 0),
    category_id BIGINT NOT NULL,
    image_url VARCHAR(2048),
    CONSTRAINT fk_books_category FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE INDEX ix_books_category_title ON books (category_id, title, id);
CREATE INDEX ix_books_title ON books (title);
CREATE INDEX ix_books_author ON books (author);
