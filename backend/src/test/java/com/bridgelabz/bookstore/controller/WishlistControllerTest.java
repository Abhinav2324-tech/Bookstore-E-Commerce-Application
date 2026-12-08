package com.bridgelabz.bookstore.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies wishlist behavior across Spring Security, HTTP, and SQL.
 * Two real fixture accounts make ownership boundaries observable.
 * Repeated requests check that a book can be saved only once.
 * Removing a book verifies the returned list reflects persisted state.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "demo"})
class WishlistControllerTest {
    @Autowired private MockMvc http;
    @Autowired private ObjectMapper json;

    @Test
    void savesOnlyOneCopyAndKeepsCustomerListsSeparate() throws Exception {
        String owner = DemoApiClient.customer(http, json, "wishlist-owner");
        String another = DemoApiClient.customer(http, json, "wishlist-other");
        // Save the same fixture book twice and expect a single record.
        for (int attempt = 0; attempt < 2; attempt++) {
            http.perform(post("/api/wishlist/add/ink-and-tide").header("Authorization", owner))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        }
        http.perform(post("/api/wishlist/add/not-in-catalog").header("Authorization", owner))
                .andExpect(status().isNotFound());
        http.perform(get("/api/wishlist").header("Authorization", another))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        http.perform(delete("/api/wishlist/remove/ink-and-tide").header("Authorization", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        http.perform(get("/api/wishlist")).andExpect(status().isUnauthorized());
    }
}
