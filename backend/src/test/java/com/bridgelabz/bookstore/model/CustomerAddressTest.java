package com.bridgelabz.bookstore.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link CustomerAddress} can move the default address flag.
 * Toggle the checkout default without mutating the destination fields.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class CustomerAddressTest {
    @Test
    void canMoveTheDefaultAddressFlag() throws Exception {
        // Toggle the checkout default without mutating the destination fields.
        var address = new CustomerAddress(new BookstoreUser("Reader", "reader@example.com", "hash"), "Home", "Reader", "1234567890", "1 Main Street",
                    null, "Pune", "Maharashtra", "411001", "India", null, false);
        assertFalse(address.isDefault());
        address.markDefault(true);
        assertTrue(address.isDefault());
        assertEquals("Pune", address.getCity());
    }
}
