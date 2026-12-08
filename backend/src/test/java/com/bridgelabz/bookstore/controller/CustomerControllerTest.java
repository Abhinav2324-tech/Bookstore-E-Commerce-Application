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
 * Exercises customer details and address ownership through the real security chain.
 * Flyway applies the same schema used by a deployed bookstore backend.
 * Test customers use signed tokens from the existing account endpoints.
 * Saved addresses verify default selection, promotion, validation, and privacy.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CustomerControllerTest {
    @Autowired private MockMvc http;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcClient sql;

    @Test
    void customerCanUpdateContactDetailsAndSeeThemInTheirProfile() throws Exception {
        String customer = DemoApiClient.customer(http, json, "customer-details");

        http.perform(get("/api/customers/details").header("Authorization", customer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.phoneNumber").doesNotExist());
        http.perform(put("/api/customers/details").header("Authorization", customer)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"name":"Reader One","phoneNumber":"+91 98765 43210","deliveryPreference":"Call before delivery"}
                        """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Reader One"))
                .andExpect(jsonPath("$.phoneNumber").value("+91 98765 43210"))
                .andExpect(jsonPath("$.deliveryPreference").value("Call before delivery"));
        http.perform(get("/api/users/profile").header("Authorization", customer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.phoneNumber").value("+91 98765 43210"));
    }

    @Test
    void addressesArePrivateAndDefaultMovesAndPromotesOnDeletion() throws Exception {
        String owner = DemoApiClient.customer(http, json, "address-owner");
        String other = DemoApiClient.customer(http, json, "address-other");
        long home = addAddress(owner, "Home", "false");
        long office = addAddress(owner, "Office", "false");

        // The first address is the default even when the request did not select it.
        http.perform(get("/api/customers/addresses").header("Authorization", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(home))
                .andExpect(jsonPath("$[0].isDefault").value(true)).andExpect(jsonPath("$[1].isDefault").value(false));

        // A different customer cannot change or delete an address by guessing its ID.
        http.perform(put("/api/customers/addresses/{id}", home).header("Authorization", other)
                        .contentType(MediaType.APPLICATION_JSON).content(addressPayload("Home", false)))
                .andExpect(status().isNotFound());
        http.perform(delete("/api/customers/addresses/{id}", home).header("Authorization", other))
                .andExpect(status().isNotFound());
        http.perform(get("/api/customers/addresses").header("Authorization", other))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));

        http.perform(put("/api/customers/addresses/{id}/default", office).header("Authorization", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.isDefault").value(true));
        http.perform(delete("/api/customers/addresses/{id}", office).header("Authorization", owner))
                .andExpect(status().isNoContent());
        http.perform(get("/api/customers/addresses").header("Authorization", owner))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(home)).andExpect(jsonPath("$[0].isDefault").value(true));
    }

    @Test
    void migrationValidationAndSavedAddressUpdatesWork() throws Exception {
        String customer = DemoApiClient.customer(http, json, "address-validation");
        int migration = sql.sql("SELECT COUNT(*) FROM \"flyway_schema_history\" WHERE \"version\" = '6' AND \"success\" = TRUE")
                .query(Integer.class).single();
        org.junit.jupiter.api.Assertions.assertEquals(1, migration);

        http.perform(post("/api/customers/addresses").header("Authorization", customer)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"label":"Home","recipientName":"Reader","phoneNumber":"123","addressLine1":"1 Book Lane",
                         "city":"Pune","stateOrRegion":"MH","postalCode":"411001","country":"India"}
                        """))
                .andExpect(status().isBadRequest());

        long id = addAddress(customer, "Home", "true");
        http.perform(put("/api/customers/addresses/{id}", id).header("Authorization", customer)
                        .contentType(MediaType.APPLICATION_JSON).content(addressPayload("Home revised", true)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.label").value("Home revised"))
                .andExpect(jsonPath("$.addressLine2").value("Unit 2"))
                .andExpect(jsonPath("$.deliveryInstructions").value("Leave at reception"));
    }

    private long addAddress(String token, String label, String isDefault) throws Exception {
        String response = http.perform(post("/api/customers/addresses").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(addressPayload(label, Boolean.parseBoolean(isDefault))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    private static String addressPayload(String label, boolean isDefault) {
        // Keep fixture addresses realistic while varying only the behavior under test.
        return """
                {"label":"%s","recipientName":"Reader One","phoneNumber":"+91 98765 43210",
                 "addressLine1":"14 Library Road","addressLine2":"Unit 2","city":"Pune",
                 "stateOrRegion":"Maharashtra","postalCode":"411001","country":"India",
                 "deliveryInstructions":"Leave at reception","isDefault":%s}
                """.formatted(label, isDefault);
    }
}
