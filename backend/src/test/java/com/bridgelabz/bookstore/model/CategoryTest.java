package com.bridgelabz.bookstore.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link Category} maintains the catalog label.
 * Check the name returned from the same entity that is associated with a book.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class CategoryTest {
    @Test
    void maintainsTheCatalogLabel() throws Exception {
        // Check the name returned from the same entity that is associated with a book.
        var category = new Category("Repository fixture category");
        assertEquals("Repository fixture category", category.getName());
    }
}
