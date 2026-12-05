package com.bridgelabz.bookstore.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies administrator account search, privilege changes, and live dashboard data.
 * Customer and admin requests use real signed tokens through Spring Security.
 * The test checks credential privacy and the last-administrator safeguard.
 * Role changes update authorization immediately for already-issued tokens.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminControllerTest {
    @Autowired private MockMvc http;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcClient sql;

    @Test
    void administratorsSearchUsersAndReadDashboardWhileCustomersAreDenied() throws Exception {
        String customerName = "admin-list-customer";
        String customer = DemoApiClient.customer(http, json, customerName);
        String admin = adminToken("dashboard-admin");

        // Search returns a bounded safe user representation without password material.
        http.perform(get("/api/admin/users").header("Authorization", admin)
                        .param("q", customerName).param("role", "USER").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].email").value(customerName + "@example.com"))
                .andExpect(jsonPath("$.content[0].passwordHash").doesNotExist())
                .andExpect(jsonPath("$.size").value(1));

        http.perform(get("/api/admin/dashboard").header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalCustomers").value(
                        org.hamcrest.Matchers.greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.totalBooks").isNumber()).andExpect(jsonPath("$.totalOrders").isNumber())
                .andExpect(jsonPath("$.revenue").isNumber()).andExpect(jsonPath("$.recentOrders").isArray());
        http.perform(get("/api/admin/dashboard").header("Authorization", customer)).andExpect(status().isForbidden());
        http.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
    }

    @Test
    void administratorsChangeRolesImmediatelyAndCannotRemoveTheLastAdmin() throws Exception {
        // Use only this test's admin to make the final-admin protection deterministic.
        sql.sql("UPDATE users SET role = 'USER' WHERE role = 'ADMIN'").update();
        String admin = adminToken("role-admin");
        long adminId = userId("role-admin@example.com");
        String targetName = "role-target";
        String target = DemoApiClient.customer(http, json, targetName);
        long targetId = userId(targetName + "@example.com");

        http.perform(put("/api/admin/users/{id}/role", targetId)
                        .header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn().getResponse().getContentAsString();
        String targetAdmin = login(targetName + "@example.com", "DemoPassword123");
        http.perform(get("/api/admin/dashboard").header("Authorization", targetAdmin)).andExpect(status().isOk());

        // A previously issued admin token loses admin routes as soon as its stored role changes.
        http.perform(put("/api/admin/users/{id}/role", targetId).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"USER\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("USER"));
        http.perform(get("/api/admin/dashboard").header("Authorization", targetAdmin)).andExpect(status().isForbidden());

        // With one administrator remaining, the API rejects a change that would lock out all admins.
        http.perform(put("/api/admin/users/{id}/role", adminId).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"USER\"}"))
                .andExpect(status().isConflict());
        http.perform(put("/api/admin/users/{id}/role", adminId).header("Authorization", target)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"role\":\"USER\"}"))
                .andExpect(status().isForbidden());
    }

    private String adminToken(String name) throws Exception {
        DemoApiClient.customer(http, json, name);
        sql.sql("UPDATE users SET role = 'ADMIN' WHERE email = ?").param(name + "@example.com").update();
        return login(name + "@example.com", "DemoPassword123");
    }

    private String login(String email, String password) throws Exception {
        String response = http.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s","password":"%s"}
                """.formatted(email, password))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).get("accessToken").asText();
    }

    private long userId(String email) {
        return sql.sql("SELECT id FROM users WHERE email = ?").param(email).query(Long.class).single();
    }
}
