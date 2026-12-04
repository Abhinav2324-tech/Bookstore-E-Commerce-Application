package com.bridgelabz.bookstore.security;

import java.time.Duration;
import java.time.Instant;
import com.bridgelabz.bookstore.model.BookstoreUser;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

/**
 * Issues signed access tokens after the account service verifies credentials.
 * Each token identifies the account by its stable database ID.
 * The token carries the account role and a short expiration time.
 * The configured encoder signs the token using the backend's private key.
 */
@Service
public class JwtService {

    public static final String ISSUER = "bookstore-api";
    public static final Duration LIFETIME = Duration.ofMinutes(30);

    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String issue(BookstoreUser user) {
        // Use the numeric account ID as the subject so controllers can resolve the caller.
        Instant issuedAt = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(ISSUER)
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(LIFETIME))
                .subject(user.getId().toString())
                .claim("role", user.getRole().name())
                .build();

        // Pin the signing algorithm to the same algorithm the decoder accepts.
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
