package com.bridgelabz.bookstore.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Checks cart behavior using real HTTP handlers, login, and SQL persistence.
 * The demo catalog gives each test a known price and available stock.
 * The tests exercise totals, quantity changes, and removal through the API.
 * A second account checks that one customer's lines never appear in another cart.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "demo"})
class CartControllerTest {
    @Autowired private MockMvc http;
    @Autowired private ObjectMapper json;

    @Test
    void addsUpdatesRemovesAndClearsLines() throws Exception {
        String token = DemoApiClient.customer(http, json, "cart-operations");
        // Two adds combine on the same line and use its server-side unit price.
        add(token, "ink-and-tide", 2).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1098.0));
        add(token, "ink-and-tide", 1).andExpect(status().isOk()).andExpect(jsonPath("$.itemCount").value(3));
        http.perform(put("/api/cart/update").header("Authorization", token).contentType(MediaType.APPLICATION_JSON)
                .content(quantity("ink-and-tide", 1))).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(549.0));
        add(token, "quiet-orbits", 1).andExpect(status().isOk()).andExpect(jsonPath("$.total").value(1198.0));
        http.perform(delete("/api/cart/remove/ink-and-tide").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.total").value(649.0));
        http.perform(delete("/api/cart/clear").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void validatesStockQuantityAndAccountIsolation() throws Exception {
        String owner = DemoApiClient.customer(http, json, "cart-owner");
        String another = DemoApiClient.customer(http, json, "cart-other");
        // Invalid and excessive quantities must leave the original cart intact.
        add(owner, "quiet-orbits", 2).andExpect(status().isOk());
        add(owner, "quiet-orbits", 1).andExpect(status().isConflict());
        add(owner, "quiet-orbits", 0).andExpect(status().isBadRequest());
        add(owner, "nonexistent", 1).andExpect(status().isNotFound());
        http.perform(get("/api/cart").header("Authorization", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.itemCount").value(2));
        http.perform(get("/api/cart").header("Authorization", another))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
        http.perform(get("/api/cart")).andExpect(status().isUnauthorized());
    }

    private org.springframework.test.web.servlet.ResultActions add(String token, String product, int quantity) throws Exception {
        return http.perform(post("/api/cart/add").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(quantity(product, quantity)));
    }

    private static String quantity(String product, int quantity) {
        return """
                {"productId":"%s","quantity":%d}
                """.formatted(product, quantity);
    }
}
