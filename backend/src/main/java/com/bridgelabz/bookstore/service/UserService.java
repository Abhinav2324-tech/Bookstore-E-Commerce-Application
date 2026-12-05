package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.dto.UserPayloads.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.repository.UserRepository;
import com.bridgelabz.bookstore.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Implements registration, login, and self-service account changes.
 * The service normalizes email and stores BCrypt hashes.
 * Login errors use the same response for an unknown account or incorrect password.
 * Profile operations resolve the caller from the verified token subject.
 */
@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtService tokens;
    private final String unusedPasswordHash;

    public UserService(UserRepository users, PasswordEncoder passwords, JwtService tokens) {
        this.users = users;
        this.passwords = passwords;
        this.tokens = tokens;
        // Use an equivalent BCrypt check when the submitted email has no account.
        this.unusedPasswordHash = passwords.encode("unused-check-value");
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        // Catch existing accounts quickly and rely on the database constraint for concurrent requests.
        if (users.existsByEmail(email)) {
            throw duplicateEmail();
        }
        String hash = passwords.encode(requireBcryptLength(request.password()));
        try {
            // Flush now so a racing duplicate is reported as an HTTP conflict.
            return UserResponse.from(users.saveAndFlush(new BookstoreUser(request.name().strip(), email, hash)));
        } catch (DataIntegrityViolationException conflict) {
            throw duplicateEmail();
        }
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        var account = users.findByEmail(normalizeEmail(request.email()));
        // Always do a BCrypt comparison for valid-length credentials, even for an unknown email.
        String hash = account.map(BookstoreUser::getPasswordHash).orElse(unusedPasswordHash);
        if (!passwords.matches(requireBcryptLength(request.password()), hash) || account.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "The email or password is incorrect.");
        }
        BookstoreUser user = account.orElseThrow();
        // Sign the token only after credentials pass, then return public profile fields.
        return new LoginResponse(tokens.issue(user), "Bearer", JwtService.LIFETIME.toSeconds(), UserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public UserResponse profile(long userId) {
        // Read the account using the authenticated caller's ID.
        return UserResponse.from(findAccount(userId));
    }

    @Transactional
    public UserResponse updateProfile(long userId, UpdateProfileRequest request) {
        BookstoreUser user = findAccount(userId);
        // JPA persists the display-name change when the transaction commits.
        user.rename(request.name().strip());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse updateCustomerDetails(long userId, String name, String phoneNumber,
                                             String deliveryPreference) {
        BookstoreUser user = findAccount(userId);
        // Profile details are owned by the verified caller and never accept a target account ID.
        user.updateContactDetails(name.strip(), normalizeOptional(phoneNumber), normalizeOptional(deliveryPreference));
        return UserResponse.from(user);
    }

    @Transactional
    public void changePassword(long userId, ChangePasswordRequest request) {
        BookstoreUser user = findAccount(userId);
        // Verify the existing credential before replacing the stored password hash.
        if (!passwords.matches(requireBcryptLength(request.currentPassword()), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The current password is incorrect.");
        }
        user.changePasswordHash(passwords.encode(requireBcryptLength(request.newPassword())));
    }

    private BookstoreUser findAccount(long userId) {
        // A token cannot access a profile after the underlying account has been removed.
        return users.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is unavailable."));
    }

    private static String normalizeEmail(String email) {
        // Use the same canonical key at registration and login.
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private static String normalizeOptional(String value) {
        // Store omitted or whitespace-only optional values as SQL null.
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static String requireBcryptLength(String password) {
        // BCrypt limits UTF-8 bytes, which can exceed the visible character count.
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Passwords must fit within 72 UTF-8 bytes.");
        }
        return password;
    }

    private static ResponseStatusException duplicateEmail() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "An account already uses this email.");
    }
}
