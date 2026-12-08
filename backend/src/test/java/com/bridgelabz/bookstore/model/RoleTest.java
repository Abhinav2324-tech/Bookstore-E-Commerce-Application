package com.bridgelabz.bookstore.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link Role} keeps stable persisted role names.
 * Verify the role names used in persisted accounts and access-token claims.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class RoleTest {
    @Test
    void keepsStablePersistedRoleNames() throws Exception {
        // Verify the role names used in persisted accounts and access-token claims.
        assertEquals(Role.USER, Role.valueOf("USER"));
        assertEquals(Role.ADMIN, Role.valueOf("ADMIN"));
        assertEquals(2, Role.values().length);
    }
}
