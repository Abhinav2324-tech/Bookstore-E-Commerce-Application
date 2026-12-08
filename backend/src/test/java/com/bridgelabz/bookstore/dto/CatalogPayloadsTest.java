package com.bridgelabz.bookstore.dto;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link CatalogPayloads} rejects blank category names.
 * Validate the request before an invalid category can reach the database.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class CatalogPayloadsTest {
    @Test
    void rejectsBlankCategoryNames() throws Exception {
        // Validate the request before an invalid category can reach the database.
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            assertFalse(validator.validate(new CatalogPayloads.CategoryRequest("   ")).isEmpty());
            assertTrue(validator.validate(new CatalogPayloads.CategoryRequest("History")).isEmpty());
        }
    }
}
