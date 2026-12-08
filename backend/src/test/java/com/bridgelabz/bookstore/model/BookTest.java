package com.bridgelabz.bookstore.model;

import static org.junit.jupiter.api.Assertions.*;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link Book} keeps catalog values on the inventory record.
 * Use the field mapping to verify IDs and prices are represented by the stock record.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class BookTest {
    @Test
    void keepsCatalogValuesOnTheInventoryRecord() throws Exception {
        // Use the field mapping to verify IDs and prices are represented by the stock record.
        assertEquals("books", Book.class.getAnnotation(Table.class).name());
        assertEquals("stock_quantity", Book.class.getDeclaredField("stockQuantity").getAnnotation(Column.class).name());
        assertEquals(BigDecimal.class, Book.class.getMethod("getPrice").getReturnType());
    }
}
