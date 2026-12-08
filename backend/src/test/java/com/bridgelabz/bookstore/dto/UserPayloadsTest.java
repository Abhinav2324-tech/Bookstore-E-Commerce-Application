package com.bridgelabz.bookstore.dto;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.validation.Validation;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link UserPayloads} rejects malformed registration.
 * Validate a request containing a blank name, invalid email, and short password.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class UserPayloadsTest {
    @Test
    void rejectsMalformedRegistration() throws Exception {
        // Validate a request containing a blank name, invalid email, and short password.
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var request = new UserPayloads.RegisterRequest("", "invalid", "short");
            var fields = factory.getValidator().validate(request).stream()
                    .map(problem -> problem.getPropertyPath().toString()).collect(Collectors.toSet());
            assertEquals(Set.of("name", "email", "password"), fields);
        }
    }
}
