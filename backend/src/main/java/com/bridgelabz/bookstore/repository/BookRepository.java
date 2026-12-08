package com.bridgelabz.bookstore.repository;

import com.bridgelabz.bookstore.model.Book;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Loads books for public catalog pages and dependent feature lookups.
 * A single paged query applies optional text, category, and price filters.
 * Search text matches titles, authors, and category names without case sensitivity.
 * The count query mirrors filtering so page metadata reflects the same result set.
 */
public interface BookRepository extends JpaRepository<Book, Long> {
    @Query(value = """
            SELECT b FROM Book b JOIN b.category c
            WHERE (:term IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :term, '%'))
                OR LOWER(b.author) LIKE LOWER(CONCAT('%', :term, '%'))
                OR LOWER(c.name) LIKE LOWER(CONCAT('%', :term, '%')))
              AND (:category IS NULL OR LOWER(c.name) = LOWER(:category))
              AND (:minPrice IS NULL OR b.price >= :minPrice)
              AND (:maxPrice IS NULL OR b.price <= :maxPrice)
            """,
            countQuery = """
            SELECT COUNT(b) FROM Book b JOIN b.category c
            WHERE (:term IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :term, '%'))
                OR LOWER(b.author) LIKE LOWER(CONCAT('%', :term, '%'))
                OR LOWER(c.name) LIKE LOWER(CONCAT('%', :term, '%')))
              AND (:category IS NULL OR LOWER(c.name) = LOWER(:category))
              AND (:minPrice IS NULL OR b.price >= :minPrice)
              AND (:maxPrice IS NULL OR b.price <= :maxPrice)
            """)
    Page<Book> search(@Param("term") String term, @Param("category") String category,
                      @Param("minPrice") java.math.BigDecimal minPrice,
                      @Param("maxPrice") java.math.BigDecimal maxPrice, Pageable pageable);

    @Query("SELECT b FROM Book b JOIN FETCH b.category WHERE b.id = :id")
    Optional<Book> findDetailedById(@Param("id") long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Book b WHERE b.id = :id")
    Optional<Book> findByIdForUpdate(@Param("id") long id);

    boolean existsByIsbnIgnoreCase(String isbn);
    boolean existsByIsbnIgnoreCaseAndIdNot(String isbn, long id);
    boolean existsByCategory_Id(long categoryId);
}
