package com.bridgelabz.bookstore.model;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link CustomerOrder} copies shipping data at checkout.
 * Change the originating address after checkout and check the frozen order history.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class CustomerOrderTest {
    @Test
    void copiesShippingDataAtCheckout() throws Exception {
        // Change the originating address after checkout and check the frozen order history.
        var address = new CustomerAddress(new BookstoreUser("Reader", "reader@example.com", "hash"), "Home", "Reader", "1234567890", "1 Main Street",
                    null, "Pune", "Maharashtra", "411001", "India", null, false);
        var order = new CustomerOrder(new BookstoreUser("Reader", "reader@example.com", "hash"),
                address, BigDecimal.TEN);
        address.update("Work", "Reader", "1234567890", "2 Main Street", null,
                "Mumbai", "Maharashtra", "400001", "India", null);
        assertEquals(OrderStatus.PENDING, order.getStatus());
        assertEquals("Pune", order.getShippingCity());
        assertEquals(BigDecimal.TEN, order.getTotal());
    }
}
