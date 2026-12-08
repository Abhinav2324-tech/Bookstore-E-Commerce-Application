package com.bridgelabz.bookstore.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Creates signed-in customers for tests of catalog-dependent features.
 * Each test exercises the actual account endpoints and signing configuration.
 * Test data uses isolated fixture accounts instead of shared credentials.
 * The returned header is sent to the same API endpoints used by the React app.
 */
final class DemoApiClient {
    private DemoApiClient() {}

    static String customer(MockMvc http, ObjectMapper json, String name) throws Exception {
        // Create a unique fixture identity, then sign in through the real endpoint.
        String email = name + "@example.com";
        http.perform(post("/api/users/register").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name":"Demo Reader","email":"%s","password":"DemoPassword123"}
                        """.formatted(email))).andExpect(status().isCreated());
        String response = http.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"email":"%s","password":"DemoPassword123"}
                        """.formatted(email))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).get("accessToken").asText();
    }
}
