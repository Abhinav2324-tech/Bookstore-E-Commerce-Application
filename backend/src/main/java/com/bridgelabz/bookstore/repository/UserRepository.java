package com.bridgelabz.bookstore.repository;

import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.Role;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Reads and writes bookstore accounts through Spring Data JPA.
 * The API uses normalized email to find an account during login.
 * Authenticated requests resolve the account using its database ID.
 * The unique email constraint protects against concurrent sign-ups.
 */
public interface UserRepository extends JpaRepository<BookstoreUser, Long> {
    Optional<BookstoreUser> findByEmail(String email);
    boolean existsByEmail(String email);
    long countByRole(Role role);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT user FROM BookstoreUser user WHERE user.id = :id")
    Optional<BookstoreUser> findByIdForUpdate(@Param("id") long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT user FROM BookstoreUser user WHERE user.id = (SELECT MIN(other.id) FROM BookstoreUser other)")
    Optional<BookstoreUser> lockRoleUpdates();
}
