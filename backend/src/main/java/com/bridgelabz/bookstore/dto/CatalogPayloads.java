package com.bridgelabz.bookstore.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Defines validated administrator write payloads for books and categories.
 * Field limits match the catalog database columns and public response contract.
 * Books must select an existing category and use nonnegative price and stock.
 * Optional image URLs may be omitted while a catalog record is created.
 */
public final class CatalogPayloads {
    private CatalogPayloads() {}

    /**
     * Carries all editable book data, including its category relation.
     * Bean Validation rejects malformed or out-of-range inventory values.
     * Price accepts at most twelve integer and two fractional digits.
     * Image URL remains optional for books without cover art.
     */
    public record BookRequest(
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 160) String author,
            @NotBlank @Size(max = 20) String isbn,
            @NotNull @DecimalMin("0.00") @Digits(integer = 12, fraction = 2) BigDecimal price,
            @Min(0) int stockQuantity,
            @NotNull @Positive Long categoryId,
            @Size(max = 2048) String imageUrl,
            @Size(max = 6000) String description,
            @Size(max = 2048) String backImageUrl,
            @Size(max = 2048) String previewImageUrl) {}

    /**
     * Carries a category's display name for create and rename operations.
     * The name limit matches the persisted catalog column.
     * Service validation treats names case-insensitively for uniqueness.
     * Empty and whitespace-only names are rejected at the HTTP boundary.
     */
    public record CategoryRequest(@NotBlank @Size(max = 120) String name) {}
}
