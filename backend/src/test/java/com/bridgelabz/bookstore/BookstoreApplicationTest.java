package com.bridgelabz.bookstore;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Verifies the application's public health endpoint through Spring MVC.
 * The test uses a real in-memory SQL datasource.
 * Actuator includes the datasource when computing the overall status.
 * A failed application or database startup will prevent this check from passing.
 */
@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class BookstoreApplicationTest {

    @Autowired
    private MockMvc http;

    @Test
    void healthReportsTheApplicationAndDatasourceAreUp() throws Exception {
        // Call the same public URL used by developers and deployment health checks.
        http.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }
}
