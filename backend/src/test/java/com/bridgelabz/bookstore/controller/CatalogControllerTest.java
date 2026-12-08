package com.bridgelabz.bookstore.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bridgelabz.bookstore.service.CatalogLookup;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies the migrated catalog schema, public reads, and database lookup adapter.
 * Tests use a real in-memory database with the same Flyway migrations as production.
 * Fixture rows represent products that storefront and cart requests can share.
 * The test profile omits demo so only the persisted catalog adapter is active.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CatalogControllerTest {
    @Autowired private MockMvc http;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcClient sql;
    @Autowired private CatalogLookup catalog;

    private long bookId;

    @BeforeEach
    void seedCatalogRows() {
        // Keep tests repeatable while preserving the production migration-managed schema.
        sql.sql("DELETE FROM books").update();
        sql.sql("DELETE FROM categories").update();
        sql.sql("INSERT INTO categories (name) VALUES ('Fantasy')").update();
        long categoryId = sql.sql("SELECT id FROM categories WHERE name = 'Fantasy'").query(Long.class).single();
        sql.sql("INSERT INTO books (title, author, isbn, price, stock_quantity, category_id, image_url) "
                        + "VALUES ('Ink and Tide', 'Mira Sen', '9780000000001', 549.00, 8, ?, 'https://example.test/ink.jpg')")
                .param(categoryId).update();
        bookId = sql.sql("SELECT id FROM books WHERE isbn = '9780000000001'").query(Long.class).single();
        sql.sql("INSERT INTO books (title, author, isbn, price, stock_quantity, category_id) "
                        + "VALUES ('River Atlas', 'Dev Rao', '9780000000002', 329.00, 2, ?)")
                .param(categoryId).update();
    }

    @Test
    void migrationAndPublicCatalogEndpointsExposePersistedBooks() throws Exception {
        // Flyway must apply the next migration after the existing feedback schema.
        int migration = sql.sql("SELECT COUNT(*) FROM \"flyway_schema_history\" WHERE \"version\" = '5' AND \"success\" = TRUE")
                .query(Integer.class).single();
        org.junit.jupiter.api.Assertions.assertEquals(1, migration);

        http.perform(get("/api/products").param("page", "0").param("size", "1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.totalElements").value(2)).andExpect(jsonPath("$.size").value(1));
        http.perform(get("/api/products/{id}", bookId))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Ink and Tide"))
                .andExpect(jsonPath("$.stockQuantity").value(8)).andExpect(jsonPath("$.category.name").value("Fantasy"));
        http.perform(get("/api/categories"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].name").value("Fantasy"));
    }

    @Test
    void searchFiltersCategoriesAndUnknownBooksBehaveAsSpecified() throws Exception {
        // Search matches author and category terms; exact category and price filters combine.
        http.perform(get("/api/products").param("q", "DEV").param("category", "fantasy")
                        .param("minPrice", "300").param("maxPrice", "400"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("River Atlas"));
        http.perform(get("/api/products/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void catalogLookupReturnsCurrentDatabaseTitlePriceAndStock() {
        // Downstream cart code receives the same ID, title, price, and live quantity as the row.
        var found = catalog.find(Long.toString(bookId)).orElseThrow();
        org.junit.jupiter.api.Assertions.assertEquals("Ink and Tide", found.title());
        org.junit.jupiter.api.Assertions.assertEquals("549.00", found.price().toPlainString());
        org.junit.jupiter.api.Assertions.assertEquals(8, found.availableStock());
        org.junit.jupiter.api.Assertions.assertTrue(catalog.find("not-a-number").isEmpty());
    }

    // Cover both entity types through the same admin routes used by the frontend.
    @Test
    void administratorCanCreateEditAndDeleteBooksAndCategories() throws Exception {
        String admin = adminToken("catalog-crud");
        String categoryResponse = http.perform(post("/api/categories").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"name":"  New Fiction  "}
                                """))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("New Fiction"))
                .andReturn().getResponse().getContentAsString();
        long categoryId = json.readTree(categoryResponse).get("id").asLong();

        http.perform(put("/api/categories/{id}", categoryId).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"name":"New Stories"}
                                """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("New Stories"));

        String bookResponse = http.perform(post("/api/products").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(bookPayload(categoryId, "9781000000001", "First Draft", 4)))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.category.name").value("New Stories"))
                .andExpect(jsonPath("$.stockQuantity").value(4))
                .andReturn().getResponse().getContentAsString();
        long createdBookId = json.readTree(bookResponse).get("id").asLong();

        http.perform(put("/api/products/{id}", createdBookId).header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(bookPayload(categoryId, "9781000000001", "Revised Draft", 9)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Revised Draft"))
                .andExpect(jsonPath("$.stockQuantity").value(9));
        http.perform(delete("/api/products/{id}", createdBookId).header("Authorization", admin))
                .andExpect(status().isNoContent());
        http.perform(delete("/api/categories/{id}", categoryId).header("Authorization", admin))
                .andExpect(status().isNoContent());
    }

    // Reject unauthorized writes, invalid relations, duplicate names, and used categories.
    @Test
    void catalogWritesRequireAdminAndProtectReferencedRecords() throws Exception {
        String customer = DemoApiClient.customer(http, json, "catalog-customer");
        http.perform(post("/api/categories").header("Authorization", customer)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"name":"Customer Category"}
                                """))
                .andExpect(status().isForbidden());

        String admin = adminToken("catalog-constraints");
        http.perform(post("/api/categories").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"name":" fantasy "}
                                """))
                .andExpect(status().isConflict());
        http.perform(post("/api/products").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookPayload(999999, "9781000000002", "Missing Category Book", 1)))
                .andExpect(status().isNotFound());
        http.perform(post("/api/products").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"title":"Invalid Stock","author":"Writer","isbn":"9781000000003",
                                 "price":12.50,"stockQuantity":-1,"categoryId":1}
                                """))
                .andExpect(status().isBadRequest());
        http.perform(delete("/api/categories/{id}",
                        sql.sql("SELECT id FROM categories WHERE name = 'Fantasy'").query(Long.class).single())
                        .header("Authorization", admin))
                .andExpect(status().isConflict());
    }

    // Keep saved customer references valid until they are explicitly removed.
    @Test
    void bookCannotBeDeletedWhileCustomerRecordsReferToIt() throws Exception {
        String admin = adminToken("catalog-reference-admin");
        long categoryId = sql.sql("SELECT id FROM categories WHERE name = 'Fantasy'").query(Long.class).single();
        String bookResponse = http.perform(post("/api/products").header("Authorization", admin)
                        .contentType(MediaType.APPLICATION_JSON).content(bookPayload(categoryId, "9781000000004", "Saved Book", 3)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long createdBookId = json.readTree(bookResponse).get("id").asLong();
        long adminId = sql.sql("SELECT id FROM users WHERE email = 'catalog-reference-admin@example.com'")
                .query(Long.class).single();
        sql.sql("INSERT INTO wishlist_items (user_id, product_id, title) VALUES (?, ?, ?)")
                .params(adminId, Long.toString(createdBookId), "Saved Book").update();

        http.perform(delete("/api/products/{id}", createdBookId).header("Authorization", admin))
                .andExpect(status().isConflict());
        sql.sql("DELETE FROM wishlist_items WHERE product_id = ?").param(Long.toString(createdBookId)).update();
        http.perform(delete("/api/products/{id}", createdBookId).header("Authorization", admin))
                .andExpect(status().isNoContent());
    }

    private String adminToken(String name) throws Exception {
        String token = DemoApiClient.customer(http, json, name);
        sql.sql("UPDATE users SET role = 'ADMIN' WHERE email = ?").param(name + "@example.com").update();
        return token;
    }

    private static String bookPayload(long categoryId, String isbn, String title, int stock) {
        // Keep the API payload fields identical to those used by the React admin form.
        return """
                {"title":"%s","author":"Catalog Writer","isbn":"%s","price":129.50,
                 "stockQuantity":%d,"categoryId":%d,"imageUrl":"https://example.test/book.jpg"}
                """.formatted(title, isbn, stock, categoryId);
    }
}
