package com.bridgelabz.bookstore.repository;

import com.bridgelabz.bookstore.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Reads catalog categories from the Flyway-managed relational schema.
 * The public catalog uses a stable name ordering for predictable results.
 * Name checks keep case-insensitive duplicates out of catalog filters.
 * Spring Data supplies the basic identity and persistence operations.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCaseAndIdNot(String name, long id);
}
