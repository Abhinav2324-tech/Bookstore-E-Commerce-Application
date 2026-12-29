package com.bridgelabz.bookstore.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApiHomeController {

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "service", "Bookstore E-Commerce API",
                "health", "/actuator/health",
                "products", "/api/products",
                "categories", "/api/categories");
    }
}
