package com.bridgelabz.bookstore.model;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link CustomerOrderItem} calculates the line total from the saved unit price.
 * Multiply a fractional price by its quantity and preserve the book snapshot.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class CustomerOrderItemTest {
    @Test
    void calculatesTheLineTotalFromTheSavedUnitPrice() throws Exception {
        // Multiply a fractional price by its quantity and preserve the book snapshot.
        var item = new CustomerOrderItem(null, "42", "Fixture", new BigDecimal("18.75"), 3);
        assertEquals("42", item.getProductId());
        assertEquals(3, item.getQuantity());
        assertEquals(new BigDecimal("56.25"), item.getLineTotal());
    }
}
