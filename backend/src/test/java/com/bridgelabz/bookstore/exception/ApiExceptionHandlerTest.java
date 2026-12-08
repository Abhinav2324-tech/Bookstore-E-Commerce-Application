package com.bridgelabz.bookstore.exception;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

/**
 * Verifies that {@link ApiExceptionHandler} returns conflict for concurrent updates.
 * Check that callers get a retryable conflict response for concurrent writes.
 * The fixture uses isolated data and checks the result seen by calling code.
 * The test stays beside the corresponding production package.
 */
class ApiExceptionHandlerTest {
    @Test
    void returnsConflictForConcurrentUpdates() throws Exception {
        // Check that callers get a retryable conflict response for concurrent writes.
        var problem = new ApiExceptionHandler().concurrentUpdate();
        assertEquals(409, problem.getStatus());
        assertTrue(problem.getDetail().contains("Reload"));
    }
}
