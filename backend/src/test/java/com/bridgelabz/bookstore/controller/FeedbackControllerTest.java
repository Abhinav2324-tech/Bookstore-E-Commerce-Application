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
 * Verifies public review reads and protected review writes through HTTP.
 * Fixture accounts make author ownership and administrator access observable.
 * The test checks that stored reviews determine the published average.
 * Test customers and books are isolated from any real bookstore catalog.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "demo"})
class FeedbackControllerTest {
    @Autowired private MockMvc http;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcClient sql;

    @Test
    void ratesBooksAndLimitsEditingAndModerationToAuthorizedAccounts() throws Exception {
        String owner = DemoApiClient.customer(http, json, "review-owner");
        String another = DemoApiClient.customer(http, json, "review-other");
        String reviewPath = "/api/feedback/" + review(owner, 5);
        String secondPath = "/api/feedback/" + review(another, 3);

        // Public reads return both stored reviews and their computed average.
        http.perform(get("/api/feedback/product/ink-and-tide"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        http.perform(get("/api/feedback/product/ink-and-tide/rating"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.count").value(2))
                .andExpect(jsonPath("$.average").value(4.0));
        http.perform(post("/api/feedback").header("Authorization", owner).contentType(MediaType.APPLICATION_JSON)
                .content(reviewPayload(4))).andExpect(status().isConflict());

        // A different customer cannot edit or delete a review or enter the admin list.
        String change = """
                {"rating":4,"comment":"Updated review"}
                """;
        http.perform(put(reviewPath).header("Authorization", another)
                .contentType(MediaType.APPLICATION_JSON).content(change)).andExpect(status().isNotFound());
        http.perform(delete(reviewPath).header("Authorization", another)).andExpect(status().isNotFound());
        http.perform(get("/api/admin/feedback").header("Authorization", another)).andExpect(status().isForbidden());
        http.perform(put(reviewPath).header("Authorization", owner)
                .contentType(MediaType.APPLICATION_JSON).content(change))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rating").value(4));
        http.perform(delete(secondPath).header("Authorization", another)).andExpect(status().isNoContent());

        // Promote only a fixture user and acquire a token that carries the signed admin claim.
        DemoApiClient.customer(http, json, "review-admin");
        sql.sql("UPDATE users SET role = 'ADMIN' WHERE email = ?").param("review-admin@example.com").update();
        String login = http.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"review-admin@example.com","password":"DemoPassword123"}
                """)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String admin = "Bearer " + json.readTree(login).get("accessToken").asText();
        http.perform(get("/api/admin/feedback").header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        // A previously issued admin token must respect a later role change.
        sql.sql("UPDATE users SET role = 'USER' WHERE email = ?").param("review-admin@example.com").update();
        http.perform(delete(reviewPath).header("Authorization", admin)).andExpect(status().isNotFound());
        sql.sql("UPDATE users SET role = 'ADMIN' WHERE email = ?").param("review-admin@example.com").update();
        http.perform(delete(reviewPath).header("Authorization", admin)).andExpect(status().isNoContent());
        http.perform(get("/api/feedback/product/ink-and-tide/rating"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.count").value(0));
    }

    /**
     * Verifies an independent star rating from selection through public aggregation.
     * A rating alone does not appear as a written comment.
     * Saving a later comment uses the same underlying record as the rating.
     * Clicking a different star preserves that comment without adding a duplicate.
     */
    @Test
    void savesStarSelectionsAndPreservesWrittenReviews() throws Exception {
        String token = DemoApiClient.customer(http, json, "rating-only");
        String product = "/api/feedback/product/ink-and-tide";

        // The protected endpoint rejects visitors who have not signed in.
        http.perform(put(product + "/my-rating").contentType(MediaType.APPLICATION_JSON)
                .content("{\"rating\":3}")).andExpect(status().isUnauthorized());
        String response = http.perform(put(product + "/my-rating").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":3}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rating").value(3))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(response).get("id").asLong();
        http.perform(get(product)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        http.perform(get(product + "/rating")).andExpect(status().isOk())
                .andExpect(jsonPath("$.average").value(3.0)).andExpect(jsonPath("$.count").value(1));

        // A written review and a later star click share one identity and one rating.
        http.perform(put("/api/feedback/" + id).header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":3,\"comment\":\"Worth reading\"}"))
                .andExpect(status().isOk());
        http.perform(put(product + "/my-rating").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":5}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.comment").value("Worth reading"));
        http.perform(get(product + "/my-rating").header("Authorization", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.rating").value(5));
        http.perform(delete("/api/feedback/" + id).header("Authorization", token)).andExpect(status().isNoContent());
    }

    private long review(String token, int rating) throws Exception {
        // Create a real review and return the generated identifier used by the protected routes.
        String response = http.perform(post("/api/feedback").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content(reviewPayload(rating)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    private static String reviewPayload(int rating) {
        return """
                {"productId":"ink-and-tide","rating":%s,"comment":"A good read"}
                """.formatted(rating);
    }
}
