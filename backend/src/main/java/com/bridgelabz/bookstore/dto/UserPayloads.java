package com.bridgelabz.bookstore.dto;

import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Defines the request and response shapes for account APIs.
 * Bean Validation checks incoming fields at the HTTP boundary.
 * Account responses expose identity fields needed by the frontend.
 * Password hashes and persistence fields stay inside the backend.
 */
public final class UserPayloads {

    private UserPayloads() {
        // This class groups the related request and response records.
    }

    // Registration accepts customer details and the initial password.
    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 8, max = 72) String password) {}

    // Login uses the existing account email and password.
    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(max = 72) String password) {}

    // The login address stays fixed when a customer edits a profile.
    public record UpdateProfileRequest(@NotBlank @Size(max = 100) String name) {}

    // The current password proves that the caller can change this credential.
    public record ChangePasswordRequest(
            @NotBlank @Size(max = 72) String currentPassword,
            @NotBlank @Size(min = 8, max = 72) String newPassword) {}

    public record UserResponse(Long id, String name, String email, Role role,
                               String phoneNumber, String deliveryPreference) {
        public static UserResponse from(BookstoreUser user) {
            // Copy only fields that are safe for the HTTP response.
            return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                    user.getPhoneNumber(), user.getDeliveryPreference());
        }
    }

    // The frontend sends accessToken in the Authorization bearer header.
    public record LoginResponse(String accessToken, String tokenType, long expiresIn, UserResponse user) {}
}
