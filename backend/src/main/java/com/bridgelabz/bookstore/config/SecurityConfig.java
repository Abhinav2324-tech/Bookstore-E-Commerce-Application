package com.bridgelabz.bookstore.config;

import com.bridgelabz.bookstore.security.JwtService;
import com.bridgelabz.bookstore.repository.UserRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;

/**
 * Defines access rules and token validation for the bookstore REST API.
 * Spring Security checks bearer tokens without storing HTTP sessions.
 * Customer and administrator privileges come from the signed role claim.
 * Only explicitly configured frontend origins receive cross-origin access.
 */
@Configuration
public class SecurityConfig {

    private final UserRepository users;

    public SecurityConfig(UserRepository users) {
        this.users = users;
    }

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        // This API uses Authorization bearer headers, so Spring should not create login sessions.
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(access -> access
                        // Allow the API entry point, health checks, registration, and login without a token.
                        .requestMatchers(HttpMethod.GET, "/", "/actuator/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/users/register", "/api/users/login").permitAll()
                        // Expose public reads once the product and feedback modules are added.
                        .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/*",
                                "/api/categories", "/api/feedback/product/*", "/api/feedback/product/*/rating").permitAll()
                        // Reserve review writes for customers and allow administrators to moderate by deletion.
                        .requestMatchers("/api/feedback/product/*/my-rating").hasRole("USER")
                        .requestMatchers(HttpMethod.POST, "/api/feedback").hasRole("USER")
                        .requestMatchers(HttpMethod.PUT, "/api/feedback/*").hasRole("USER")
                        .requestMatchers(HttpMethod.DELETE, "/api/feedback/*").hasAnyRole("USER", "ADMIN")
                        // Protect catalog changes and administrative operations before their routes exist.
                        .requestMatchers("/api/admin/**", "/api/orders/all", "/api/orders/*/status",
                                "/api/products/**", "/api/categories/**").hasRole("ADMIN")
                        .requestMatchers("/api/cart/**", "/api/wishlist/**", "/api/customers/**",
                                "/api/orders/**").hasRole("USER")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(resource -> resource
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        // Persist BCrypt hashes and use the same encoder for password verification.
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecretKey jwtKey(@Value("${bookstore.jwt.secret}") String configuredKey) {
        // Require a Base64 key with at least 256 bits for HS256 signing.
        byte[] bytes = Base64.getDecoder().decode(configuredKey);
        if (bytes.length < 32) {
            throw new IllegalArgumentException("BOOKSTORE_JWT_SECRET must contain at least 32 Base64-encoded bytes.");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(SecretKey key) {
        // Keep signing material on the backend.
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder jwtDecoder(SecretKey key) {
        // Verify the signature, algorithm, issuer, and expiration before accepting a token.
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(JwtService.ISSUER));
        return decoder;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${bookstore.cors.allowed-origin}") String allowedOrigin) {
        // Allow the frontend to send its bearer header and JSON requests.
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(allowedOrigin));
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return source;
    }

    private JwtAuthenticationConverter jwtAuthenticationConverter() {
        // Resolve current privileges from the account row so role changes take effect immediately.
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> users.findById(Long.parseLong(jwt.getSubject()))
                .<java.util.Collection<GrantedAuthority>>map(user -> List.of(
                        new SimpleGrantedAuthority("ROLE_" + user.getRole().name())))
                .orElseGet(List::of));
        return converter;
    }
}
