package com.bridgelabz.bookstore.dto;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link CustomerPayloads} rejects oversized contact details.
 * Exercise the character limit used by the customer profile endpoint.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class CustomerPayloadsTest {
    @Test
    void rejectsOversizedContactDetails() throws Exception {
        // Exercise the character limit used by the customer profile endpoint.
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var request = new CustomerPayloads.UpdateDetailsRequest("Reader", "1".repeat(21), null);
            var errors = factory.getValidator().validate(request);
            assertTrue(errors.stream().anyMatch(error -> error.getPropertyPath().toString().equals("phoneNumber")));
        }
    }
}
