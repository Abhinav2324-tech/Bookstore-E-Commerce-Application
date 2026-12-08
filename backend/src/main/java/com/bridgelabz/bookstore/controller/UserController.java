package com.bridgelabz.bookstore.controller;

import com.bridgelabz.bookstore.dto.UserPayloads.*;
import com.bridgelabz.bookstore.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes bookstore registration, login, and profile endpoints.
 * Request DTOs are validated as soon as JSON is bound.
 * Authenticated endpoints take the account ID from the verified token.
 * The service owns credential verification and database updates.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        // Registration creates a customer account and returns its public details.
        return users.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        // Return a bearer token only once the service has verified the credentials.
        return users.login(request);
    }

    @GetMapping("/profile")
    public UserResponse profile(@AuthenticationPrincipal Jwt jwt) {
        // Use the authenticated subject rather than a user ID supplied by the client.
        return users.profile(Long.parseLong(jwt.getSubject()));
    }

    @PutMapping("/profile")
    public UserResponse updateProfile(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody UpdateProfileRequest request) {
        // Apply the edit to the signed-in account.
        return users.updateProfile(Long.parseLong(jwt.getSubject()), request);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ChangePasswordRequest request) {
        // A successful password change has no response body.
        users.changePassword(Long.parseLong(jwt.getSubject()), request);
    }
}
