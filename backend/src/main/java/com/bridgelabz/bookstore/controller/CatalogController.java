package com.bridgelabz.bookstore.controller;

import com.bridgelabz.bookstore.service.CatalogService;
import com.bridgelabz.bookstore.service.CatalogService.BookPage;
import com.bridgelabz.bookstore.service.CatalogService.BookView;
import com.bridgelabz.bookstore.service.CatalogService.CategoryView;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes public book and category reads for the bookstore storefront.
 * Product listing supports text search, category and price filters, and pagination.
 * Detail responses include inventory values used to explain book availability.
 * Administrative write routes will be added in the follow-up catalog work.
 */
@RestController
@Validated
public class CatalogController {
    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/api/products")
    public BookPage products(@RequestParam(required = false) String q,
                            @RequestParam(required = false) String category,
                            @RequestParam(required = false) @DecimalMin("0.00") BigDecimal minPrice,
                            @RequestParam(required = false) @DecimalMin("0.00") BigDecimal maxPrice,
                            @RequestParam(defaultValue = "0") @Min(0) int page,
                            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        // Reject an inverted price range instead of silently returning a confusing empty page.
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "minPrice must not exceed maxPrice.");
        }
        return catalog.search(q, category, minPrice, maxPrice, page, size);
    }

    @GetMapping("/api/products/{id}")
    public BookView product(@PathVariable long id) {
        // CatalogService converts an unknown generated book ID into a public 404 response.
        return BookView.from(catalog.require(id));
    }

    @GetMapping("/api/categories")
    public List<CategoryView> categories() {
        // Categories are public storefront data and need no customer token.
        return catalog.categories();
    }
}
