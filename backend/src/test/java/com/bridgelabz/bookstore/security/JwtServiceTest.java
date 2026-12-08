package com.bridgelabz.bookstore.security;

import static org.junit.jupiter.api.Assertions.*;
import com.bridgelabz.bookstore.model.BookstoreUser;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.util.ReflectionTestUtils;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link JwtService} issues tokens with the account identity and expiry.
 * Capture claims with an encoder that returns a fixture token.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class JwtServiceTest {
    @Test
    void issuesTokensWithTheAccountIdentityAndExpiry() throws Exception {
        // Capture claims with an encoder that returns a fixture token.
        var captured = new AtomicReference<JwtEncoderParameters>();
        JwtEncoder encoder = parameters -> {
            captured.set(parameters);
            return Jwt.withTokenValue("signed-fixture").header("alg", "HS256").claim("sub", "42").build();
        };
        var user = new BookstoreUser("Reader", "jwt-fixture@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 42L);
        assertEquals("signed-fixture", new JwtService(encoder).issue(user));
        var claims = captured.get().getClaims();
        assertEquals("42", claims.getSubject());
        assertEquals("USER", claims.getClaimAsString("role"));
        assertEquals(JwtService.LIFETIME, Duration.between(claims.getIssuedAt(), claims.getExpiresAt()));
    }
}
