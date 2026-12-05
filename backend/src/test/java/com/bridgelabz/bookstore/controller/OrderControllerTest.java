package com.bridgelabz.bookstore.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Exercises checkout, inventory, order history, cancellation, and admin status updates.
 * Tests use the migrated H2 schema and signed tokens from the account API.
 * Each scenario inserts a unique persisted book and saves a real delivery address.
 * Requests run through the production security rules and HTTP response mapping.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrderControllerTest {
    @Autowired private MockMvc http;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcClient sql;

    @Test
    void checkoutSnapshotsCurrentPriceDeductsStockAndClearsCart() throws Exception {
        Fixture fixture = fixture("order-checkout", 5);
        addToCart(fixture, 2);

        String response = http.perform(post("/api/orders").header("Authorization", fixture.customer())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.total").value(200.0)).andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.shippingAddress.city").value("Pune"))
                .andReturn().getResponse().getContentAsString();
        long orderId = json.readTree(response).get("id").asLong();

        // Checkout stores the order, consumes current inventory, and empties the cart atomically.
        http.perform(get("/api/orders/{id}", orderId).header("Authorization", fixture.customer()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].title").value("Order Book"));
        http.perform(get("/api/orders").header("Authorization", fixture.customer()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(1));
        http.perform(get("/api/cart").header("Authorization", fixture.customer()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items").isEmpty());
        org.junit.jupiter.api.Assertions.assertEquals(3, bookStock(fixture.bookId()));

        String other = DemoApiClient.customer(http, json, "order-unrelated");
        http.perform(get("/api/orders/{id}", orderId).header("Authorization", other)).andExpect(status().isNotFound());
    }

    @Test
    void checkoutRechecksStockAndPendingCancellationRestoresIt() throws Exception {
        Fixture fixture = fixture("order-cancel", 4);
        addToCart(fixture, 2);
        sql.sql("UPDATE books SET stock_quantity = 1 WHERE id = ?").param(fixture.bookId()).update();

        // A stale cart cannot oversell, and a rejected order leaves the cart untouched.
        http.perform(post("/api/orders").header("Authorization", fixture.customer())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isConflict());
        http.perform(get("/api/cart").header("Authorization", fixture.customer()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.itemCount").value(2));

        sql.sql("UPDATE books SET stock_quantity = 4 WHERE id = ?").param(fixture.bookId()).update();
        String response = http.perform(post("/api/orders").header("Authorization", fixture.customer())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long orderId = json.readTree(response).get("id").asLong();
        org.junit.jupiter.api.Assertions.assertEquals(2, bookStock(fixture.bookId()));

        http.perform(post("/api/orders/{id}/cancel", orderId).header("Authorization", fixture.customer()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELLED"));
        org.junit.jupiter.api.Assertions.assertEquals(4, bookStock(fixture.bookId()));
        http.perform(post("/api/orders/{id}/cancel", orderId).header("Authorization", fixture.customer()))
                .andExpect(status().isConflict());
    }

    @Test
    void administratorControlsStatusAndCustomersCannotReadAdminQueue() throws Exception {
        Fixture fixture = fixture("order-status", 3);
        addToCart(fixture, 1);
        String response = http.perform(post("/api/orders").header("Authorization", fixture.customer())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long orderId = json.readTree(response).get("id").asLong();

        http.perform(get("/api/orders/all").header("Authorization", fixture.customer())).andExpect(status().isForbidden());
        String admin = adminToken("order-admin");
        http.perform(get("/api/orders/all").header("Authorization", admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(org.hamcrest.Matchers.greaterThanOrEqualTo(1)));
        updateOrderStatus(admin, orderId, "PROCESSING");
        updateOrderStatus(admin, orderId, "SHIPPED");
        updateOrderStatus(admin, orderId, "DELIVERED");
        http.perform(get("/api/orders/{id}", orderId).header("Authorization", fixture.customer()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DELIVERED"));
        http.perform(post("/api/orders/{id}/cancel", orderId).header("Authorization", fixture.customer()))
                .andExpect(status().isConflict());
    }

    private Fixture fixture(String customerName, int stock) throws Exception {
        String marker = UUID.randomUUID().toString();
        String category = "Order " + marker;
        String isbn = "978" + Math.abs(java.util.concurrent.ThreadLocalRandom.current().nextLong(1_000_000_000L, 9_999_999_999L));
        sql.sql("INSERT INTO categories (name) VALUES (?)").param(category).update();
        long categoryId = sql.sql("SELECT id FROM categories WHERE name = ?").param(category).query(Long.class).single();
        sql.sql("INSERT INTO books (title, author, isbn, price, stock_quantity, category_id) "
                        + "VALUES ('Order Book', 'Test Author', ?, 100.00, ?, ?)")
                .params(isbn, stock, categoryId).update();
        long bookId = sql.sql("SELECT id FROM books WHERE isbn = ?").param(isbn).query(Long.class).single();
        String customer = DemoApiClient.customer(http, json, customerName);
        String address = http.perform(post("/api/customers/addresses").header("Authorization", customer)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                        {"label":"Home","recipientName":"Test Reader","phoneNumber":"+91 98765 43210",
                         "addressLine1":"14 Library Road","city":"Pune","stateOrRegion":"Maharashtra",
                         "postalCode":"411001","country":"India","isDefault":true}
                        """))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return new Fixture(customer, bookId, json.readTree(address).get("id").asLong());
    }

    private void addToCart(Fixture fixture, int quantity) throws Exception {
        http.perform(post("/api/cart/add").header("Authorization", fixture.customer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"productId\":\"%d\",\"quantity\":%d}"
                                .formatted(fixture.bookId(), quantity)))
                .andExpect(status().isOk());
    }

    private int bookStock(long id) {
        return sql.sql("SELECT stock_quantity FROM books WHERE id = ?").param(id).query(Integer.class).single();
    }

    private String adminToken(String name) throws Exception {
        DemoApiClient.customer(http, json, name);
        sql.sql("UPDATE users SET role = 'ADMIN' WHERE email = ?").param(name + "@example.com").update();
        String response = http.perform(post("/api/users/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"email":"%s@example.com","password":"DemoPassword123"}
                """.formatted(name))).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + json.readTree(response).get("accessToken").asText();
    }

    private void updateOrderStatus(String admin, long orderId, String next) throws Exception {
        // The signed admin role is required for all fulfillment status changes.
        http.perform(put("/api/orders/{id}/status", orderId).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"%s\"}".formatted(next)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value(next));
    }

    private record Fixture(String customer, long bookId, long addressId) {}
}
