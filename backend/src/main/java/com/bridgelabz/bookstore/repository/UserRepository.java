package com.bridgelabz.bookstore.repository;

import com.bridgelabz.bookstore.model.BookstoreUser;
import java.util.Optional;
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
}
