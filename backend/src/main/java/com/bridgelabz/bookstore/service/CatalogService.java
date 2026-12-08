package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.model.Book;
import com.bridgelabz.bookstore.model.Category;
import com.bridgelabz.bookstore.dto.CatalogPayloads.BookRequest;
import com.bridgelabz.bookstore.dto.CatalogPayloads.CategoryRequest;
import com.bridgelabz.bookstore.repository.BookRepository;
import com.bridgelabz.bookstore.repository.CatalogReferenceRepository;
import com.bridgelabz.bookstore.repository.CategoryRepository;
import java.util.Locale;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Provides public catalog reads and administrator catalog management operations.
 * Search and filtering run in the database before page limits are applied.
 * The same persisted book data backs the cart and other catalog consumers.
 * Catalog writes validate category references and preserve customer data integrity.
 */
@Service
public class CatalogService {
    private final BookRepository books;
    private final CategoryRepository categories;
    private final CatalogReferenceRepository references;

    public CatalogService(BookRepository books, CategoryRepository categories, CatalogReferenceRepository references) {
        this.books = books;
        this.categories = categories;
        this.references = references;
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

    /**
     * Creates a normalized category after checking its case-insensitive name.
     * The repository flushes before returning so uniqueness conflicts are mapped.
     * The returned view contains only the generated ID and public category name.
     * Administrator authorization is enforced at the HTTP security boundary.
     */
    @Transactional
    public CategoryView createCategory(CategoryRequest request) {
        String name = clean(request.name());
        requireUniqueCategoryName(name, null);
        try {
            return CategoryView.from(categories.saveAndFlush(new Category(name)));
        } catch (DataIntegrityViolationException conflict) {
            throw duplicateCategoryName();
        }
    }

    /**
     * Renames a category without changing its generated identifier.
     * Duplicate names are rejected before persistence and checked again on flush.
     * Unknown category IDs return a not-found response.
     * Existing books keep their relation to the renamed category.
     */
    @Transactional
    public CategoryView updateCategory(long id, CategoryRequest request) {
        Category category = requireCategory(id);
        String name = clean(request.name());
        requireUniqueCategoryName(name, id);
        category.rename(name);
        try {
            return CategoryView.from(categories.saveAndFlush(category));
        } catch (DataIntegrityViolationException conflict) {
            throw duplicateCategoryName();
        }
    }

    /**
     * Removes a category only when no book still refers to it.
     * This preserves the required category relation in the catalog schema.
     * An unknown ID returns not found; a used category returns conflict.
     * The operation leaves unrelated catalog rows unchanged.
     */
    @Transactional
    public void deleteCategory(long id) {
        Category category = requireCategory(id);
        if (books.existsByCategory_Id(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Remove or reassign the books in this category before deleting it.");
        }
        categories.delete(category);
        categories.flush();
    }

    /**
     * Creates a book after normalizing text and resolving its category.
     * Duplicate ISBN values return a conflict rather than a database error.
     * A successful response includes the persisted ID and category view.
     * Bean Validation checks request bounds before the service is called.
     */
    @Transactional
    public BookView createBook(BookRequest request) {
        String isbn = clean(request.isbn()).toUpperCase(Locale.ROOT);
        requireUniqueIsbn(isbn, null);
        Book book = bookFrom(request, isbn);
        // Store editorial fields on the same record as the inventory.
        book.updateEditorial(request.description(), request.backImageUrl(), request.previewImageUrl());
        try {
            return BookView.from(books.saveAndFlush(book));
        } catch (DataIntegrityViolationException conflict) {
            throw duplicateIsbn();
        }
    }

    /**
     * Replaces editable catalog fields while retaining the generated book ID.
     * The category must exist and the ISBN must remain unique.
     * Missing book or category identifiers return not found.
     * The response maps the saved entity to the public catalog shape.
     */
    @Transactional
    public BookView updateBook(long id, BookRequest request) {
        Book book = books.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found."));
        String isbn = clean(request.isbn()).toUpperCase(Locale.ROOT);
        requireUniqueIsbn(isbn, id);
        book.updateDetails(clean(request.title()), clean(request.author()), isbn, request.price(),
                request.stockQuantity(), requireCategory(request.categoryId()), cleanOptional(request.imageUrl()));
        // Preserve fields omitted by older admin clients.
        book.updateEditorial(request.description(), request.backImageUrl(), request.previewImageUrl());
        try {
            return BookView.from(books.saveAndFlush(book));
        } catch (DataIntegrityViolationException conflict) {
            throw duplicateIsbn();
        }
    }

    /**
     * Deletes a book only after its customer references have been removed.
     * Cart, wishlist, and feedback rows keep product IDs as text values.
     * A referenced book returns conflict so customer records do not go stale.
     * Historical order snapshots remain available after an unreferenced delete.
     */
    @Transactional
    public void deleteBook(long id) {
        Book book = books.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found."));
        if (references.hasActiveReferences(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Remove this book from customer carts, wishlists, and reviews before deleting it.");
        }
        books.delete(book);
        books.flush();
    }

    private Book bookFrom(BookRequest request, String isbn) {
        // Normalize optional values and resolve the required category before persistence.
        return new Book(clean(request.title()), clean(request.author()), isbn, request.price(),
                request.stockQuantity(), requireCategory(request.categoryId()), cleanOptional(request.imageUrl()));
    }

    private Category requireCategory(long id) {
        // Invalid category IDs return a client-facing 404 instead of a database error.
        return categories.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found."));
    }

    private void requireUniqueCategoryName(String name, Long excludedId) {
        boolean duplicate = excludedId == null ? categories.existsByNameIgnoreCase(name)
                : categories.existsByNameIgnoreCaseAndIdNot(name, excludedId);
        if (duplicate) throw duplicateCategoryName();
    }

    private void requireUniqueIsbn(String isbn, Long excludedId) {
        boolean duplicate = excludedId == null ? books.existsByIsbnIgnoreCase(isbn)
                : books.existsByIsbnIgnoreCaseAndIdNot(isbn, excludedId);
        if (duplicate) throw duplicateIsbn();
    }

    private static String clean(String value) {
        return value.strip();
    }

    private static String cleanOptional(String value) {
        // Persist omitted and whitespace-only image paths as SQL null.
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static ResponseStatusException duplicateCategoryName() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "A category already uses this name.");
    }

    private static ResponseStatusException duplicateIsbn() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "A book already uses this ISBN.");
    }

    private static String blankAsNull(String value) {
        // Treat omitted and whitespace-only text filters as no filter.
        return value == null || value.isBlank() ? null : value.trim();
    }

    public record BookView(long id, String title, String author, String isbn, BigDecimal price,
                           int stockQuantity, CategoryView category, String imageUrl, String description,
                           String backImageUrl, String previewImageUrl) {
        public static BookView from(Book book) {
            return new BookView(book.getId(), book.getTitle(), book.getAuthor(), book.getIsbn(), book.getPrice(),
                    book.getStockQuantity(), CategoryView.from(book.getCategory()), book.getImageUrl(),
                    book.getDescription(), book.getBackImageUrl(), book.getPreviewImageUrl());
        }
    }

    public record CategoryView(long id, String name) {
        public static CategoryView from(com.bridgelabz.bookstore.model.Category category) {
            return new CategoryView(category.getId(), category.getName());
        }
    }

    public record BookPage(List<BookView> content, int page, int size, long totalElements, int totalPages) {}
}
