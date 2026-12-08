package com.bridgelabz.bookstore.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link BookstoreUser} preserves identity across profile changes.
 * Change the user-facing name and stored password while retaining the account email and role.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class BookstoreUserTest {
    @Test
    void preservesIdentityAcrossProfileChanges() throws Exception {
        // Change the user-facing name and stored password while retaining the account email and role.
        var user = new BookstoreUser("Original", "reader@example.com", "initial-hash");
        user.rename("Updated");
        user.changePasswordHash("replacement-hash");
        assertEquals("Updated", user.getName());
        assertEquals("reader@example.com", user.getEmail());
        assertEquals("replacement-hash", user.getPasswordHash());
        assertEquals(Role.USER, user.getRole());
    }
}
