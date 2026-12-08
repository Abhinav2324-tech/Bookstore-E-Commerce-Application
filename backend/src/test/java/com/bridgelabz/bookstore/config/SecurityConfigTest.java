package com.bridgelabz.bookstore.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Base64;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link SecurityConfig} validates jwt signing material.
 * Use decoded bytes to enforce the minimum length for a signing key.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class SecurityConfigTest {
    @Test
    void validatesJwtSigningMaterial() throws Exception {
        // Use decoded bytes to enforce the minimum length for a signing key.
        var config = new SecurityConfig(null);
        assertThrows(IllegalArgumentException.class, () -> config.jwtKey("YWJj"));
        byte[] rawKey = new byte[32];
        rawKey[0] = 42;
        assertArrayEquals(rawKey, config.jwtKey(Base64.getEncoder().encodeToString(rawKey)).getEncoded());
    }
}
