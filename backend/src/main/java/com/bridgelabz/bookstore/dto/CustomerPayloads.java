package com.bridgelabz.bookstore.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Defines validated customer contact and saved-address request bodies.
 * Customer endpoints derive ownership from the signed-in token, never these payloads.
 * Phone values accept common international formatting and can be omitted on profiles.
 * Nullable address fields represent optional second lines and delivery instructions.
 */
public final class CustomerPayloads {
    private CustomerPayloads() {}

    public record UpdateDetailsRequest(
            @NotBlank @Size(max = 100) String name,
            @Pattern(regexp = "[+0-9() .-]{7,20}") String phoneNumber,
            @Size(max = 120) String deliveryPreference) {}

    public record AddressRequest(
            @NotBlank @Size(max = 60) String label,
            @NotBlank @Size(max = 100) String recipientName,
            @NotBlank @Pattern(regexp = "[+0-9() .-]{7,20}") String phoneNumber,
            @NotBlank @Size(max = 200) String addressLine1,
            @Size(max = 200) String addressLine2,
            @NotBlank @Size(max = 100) String city,
            @NotBlank @Size(max = 100) String stateOrRegion,
            @NotBlank @Size(max = 20) String postalCode,
            @NotBlank @Size(max = 100) String country,
            @Size(max = 300) String deliveryInstructions,
            Boolean isDefault) {}
}
