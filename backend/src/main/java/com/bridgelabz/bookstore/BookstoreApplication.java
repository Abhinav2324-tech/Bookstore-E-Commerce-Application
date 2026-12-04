package com.bridgelabz.bookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Starts the bookstore's Spring Boot application.
 * The root package covers the controllers, services, and persistence layers.
 * Spring Boot loads the datasource and HTTP configuration at startup.
 * Other application modules are discovered under this package as they are added.
 */
@SpringBootApplication
public class BookstoreApplication {

    public static void main(String[] args) {
        // Pass runtime arguments through to Spring so developers can select a local profile.
        SpringApplication.run(BookstoreApplication.class, args);
    }
}
