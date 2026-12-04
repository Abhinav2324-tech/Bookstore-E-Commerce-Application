package com.bridgelabz.bookstore.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.bridgelabz.bookstore.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exercises the account API through the complete Spring Security filter chain.
 * The tests use a real database, password encoder, and JWT signing key.
 * Each scenario registers its own account so it can run independently.
 * The admin probe checks role enforcement before Bharat's admin routes exist.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(UserControllerTest.AdminProbe.class)
class UserControllerTest {

    @Autowired private MockMvc http;
    @Autowired private ObjectMapper json;
    @Autowired private UserRepository users;
    @Autowired private JdbcTemplate database;

    @Test
    void customerCanRegisterLogInAndEditProfile() throws Exception {
        // Verify normalization, public account fields, and a hash in persistent storage.
        register("Reader@Example.com");
        var stored = users.findByEmail("reader@example.com").orElseThrow();
        assertThat(stored.getPasswordHash()).startsWith("$2").isNotEqualTo("MyPassword123");

        // Authenticate and use the issued token to read and update the same account.
        String token = token("reader@example.com", "MyPassword123");
        http.perform(get("/api/users/profile").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.email").value("reader@example.com"));
        http.perform(put("/api/users/profile").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Updated Reader"}
                        """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Updated Reader"));
        assertThat(users.findById(stored.getId()).orElseThrow().getName()).isEqualTo("Updated Reader");
    }

    @Test
    void rejectsInvalidCredentialsAndUnauthenticatedRequests() throws Exception {
        register("bad-login@example.com");
        // Wrong passwords and missing accounts get matching HTTP status codes.
        http.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload("bad-login@example.com", "wrong-password")))
                .andExpect(status().isUnauthorized());
        http.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload("missing@example.com", "wrong-password")))
                .andExpect(status().isUnauthorized());

        // Protect account data both when the header is missing and when it is malformed.
        http.perform(get("/api/users/profile")).andExpect(status().isUnauthorized());
        http.perform(get("/api/users/profile").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void validatesRegistrationAndRejectsDuplicateEmail() throws Exception {
        register("duplicate@example.com");
        // Case differences cannot create another account with the same email.
        http.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registrationPayload("DUPLICATE@example.com")))
                .andExpect(status().isConflict());
        http.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Reader","email":"invalid-email","password":"short"}
                        """))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void passwordChangeRequiresCurrentPasswordAndPersistsNewHash() throws Exception {
        register("password@example.com");
        String token = token("password@example.com", "MyPassword123");

        // Reject the attempted change until the caller supplies the current password.
        http.perform(put("/api/users/password").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"currentPassword":"wrong","newPassword":"NewPassword123"}
                        """))
                .andExpect(status().isBadRequest());
        http.perform(put("/api/users/password").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"currentPassword":"MyPassword123","newPassword":"NewPassword123"}
                        """))
                .andExpect(status().isNoContent());

        // Prove the old credential stops working and the replacement can sign in.
        http.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload("password@example.com", "MyPassword123")))
                .andExpect(status().isUnauthorized());
        assertThat(token("password@example.com", "NewPassword123")).startsWith("Bearer ");
    }

    @Test
    void onlyAdministratorCanReachAnAdminEndpoint() throws Exception {
        register("admin-check@example.com");
        String customerToken = token("admin-check@example.com", "MyPassword123");

        // A token issued with the default USER role cannot pass an admin check.
        http.perform(get("/api/admin/test-probe").header("Authorization", customerToken))
                .andExpect(status().isForbidden());

        // Provision a test administrator outside the public registration endpoint.
        database.update("UPDATE users SET role = 'ADMIN' WHERE email = ?", "admin-check@example.com");
        String adminToken = token("admin-check@example.com", "MyPassword123");
        http.perform(get("/api/admin/test-probe").header("Authorization", adminToken))
                .andExpect(status().isOk());
    }

    private void register(String email) throws Exception {
        // Verify that registration returns the customer role and omits credential fields.
        http.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                        .content(registrationPayload(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    private String token(String email, String password) throws Exception {
        // Read the token from the real login response as the frontend would.
        String response = http.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload(email, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).get("accessToken").asText();
    }

    private static String registrationPayload(String email) {
        return """
                {"name":"Book Reader","email":"%s","password":"MyPassword123"}
                """.formatted(email);
    }

    private static String loginPayload(String email, String password) {
        return """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);
    }

    /**
     * Provides an admin-only endpoint for the integration test.
     * Its URL goes through the normal production authorization rules.
     * It has no business behavior or data dependencies.
     * The controller is imported only into this test context.
     */
    @RestController
    static class AdminProbe {
        @GetMapping("/api/admin/test-probe")
        String probe() {
            return "ok";
        }
    }
}
