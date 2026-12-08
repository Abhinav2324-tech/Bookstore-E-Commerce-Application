package com.bridgelabz.bookstore.repository;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.Category;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

/**
 * Verifies that {@link CategoryRepository} finds persisted categories by identity.
 * Store a distinct category and retrieve its label through the generated identity.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CategoryRepositoryTest {
    @Autowired private CategoryRepository repository;

    @Test
    void findsPersistedCategoriesByIdentity() throws Exception {
        // Store a distinct category and retrieve its label through the generated identity.
        var category = repository.saveAndFlush(new Category("Repository fixture category"));
        assertEquals("Repository fixture category", repository.findById(category.getId()).orElseThrow().getName());
    }
}
