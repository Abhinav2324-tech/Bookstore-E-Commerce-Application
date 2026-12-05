package com.bridgelabz.bookstore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Stores the public book details and current sellable stock quantity.
 * Each book has a unique ISBN and belongs to one persisted category.
 * Generated IDs are shared with cart, wishlist, and review product references.
 * Administrators manage these fields through validated catalog endpoints.
 */
@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 160)
    private String author;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "image_url", length = 2048)
    private String imageUrl;

    protected Book() {}

    public Book(String title, String author, String isbn, BigDecimal price, int stockQuantity,
                Category category, String imageUrl) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.imageUrl = imageUrl;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public Category getCategory() { return category; }
    public String getImageUrl() { return imageUrl; }

    public void updateDetails(String title, String author, String isbn, BigDecimal price,
                              int stockQuantity, Category category, String imageUrl) {
        // Replace the editable catalog fields while preserving the generated book ID.
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.category = category;
        this.imageUrl = imageUrl;
    }

    public void decreaseStock(int quantity) {
        // Checkout calls this only after locking and checking the current inventory row.
        this.stockQuantity -= quantity;
    }

    public void increaseStock(int quantity) {
        // Return cancelled order units to the same inventory record that supplied them.
        this.stockQuantity += quantity;
    }
}
