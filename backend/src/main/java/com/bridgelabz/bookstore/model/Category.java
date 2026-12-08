package com.bridgelabz.bookstore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Represents one named classification used to group catalog books.
 * Categories are stored independently so many books can share a category.
 * The unique name constraint also prevents duplicate category labels.
 * Administrators can rename or remove categories through catalog endpoints.
 */
@Entity
@Table(name = "categories")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    protected Category() {}

    public Category(String name) {
        this.name = name;
    }

    public void rename(String name) {
        // Keep the generated category ID stable when its visible label changes.
        this.name = name;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
}
