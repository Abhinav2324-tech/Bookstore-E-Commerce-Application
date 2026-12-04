package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.model.Book;
import com.bridgelabz.bookstore.repository.BookRepository;
import com.bridgelabz.bookstore.repository.CategoryRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Provides read-only catalog operations for the public storefront API.
 * Search and filtering run in the database before page limits are applied.
 * The same persisted book data backs the cart and other catalog consumers.
 * Administrator changes are intentionally outside this first catalog release.
 */
@Service
public class CatalogService {
    private final BookRepository books;
    private final CategoryRepository categories;

    public CatalogService(BookRepository books, CategoryRepository categories) {
        this.books = books;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public Book require(long id) {
        // Fetch the category with the book so response mapping never relies on an open session.
        return books.findDetailedById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found."));
    }

    @Transactional(readOnly = true)
    public BookPage search(String term, String category, BigDecimal minPrice, BigDecimal maxPrice,
                           int page, int size) {
        // A deterministic sort keeps books from shifting unpredictably between pages.
        var pageable = PageRequest.of(page, size, Sort.by("title").ascending().and(Sort.by("id").ascending()));
        var result = books.search(blankAsNull(term), blankAsNull(category), minPrice, maxPrice, pageable);
        return new BookPage(result.getContent().stream().map(BookView::from).toList(), page, size,
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional(readOnly = true)
    public List<CategoryView> categories() {
        // Sort at the database boundary so the category selector is stable.
        return categories.findAll(Sort.by("name").ascending()).stream().map(CategoryView::from).toList();
    }

    private static String blankAsNull(String value) {
        // Treat omitted and whitespace-only text filters as no filter.
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record BookView(long id, String title, String author, String isbn, BigDecimal price,
                           int stockQuantity, CategoryView category, String imageUrl) {
        public static BookView from(Book book) {
            return new BookView(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getPrice(),
                    book.getStockQuantity(), CategoryView.from(book.getCategory()), book.getImageUrl());
        }
    }

    public record CategoryView(long id, String name) {
        public static CategoryView from(com.bridgelabz.bookstore.model.Category category) {
            return new CategoryView(category.getId(), category.getName());
        }
    }

    public record BookPage(List<BookView> content, int page, int size, long totalElements, int totalPages) {}
}
