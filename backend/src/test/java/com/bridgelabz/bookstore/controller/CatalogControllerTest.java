package com.bridgelabz.bookstore.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bridgelabz.bookstore.service.CatalogLookup;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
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
}
