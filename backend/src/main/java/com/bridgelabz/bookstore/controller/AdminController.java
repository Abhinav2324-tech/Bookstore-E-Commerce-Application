package com.bridgelabz.bookstore.controller;

import com.bridgelabz.bookstore.model.Role;
import com.bridgelabz.bookstore.service.AdminService;
import com.bridgelabz.bookstore.service.AdminService.AdminUserPage;
import com.bridgelabz.bookstore.service.AdminService.AdminUserView;
import com.bridgelabz.bookstore.service.AdminService.DashboardView;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * Exposes administrator dashboard metrics and customer account management.
 * SecurityConfig requires the signed ADMIN role for every route in this controller.
 * Account list responses omit passwords and support search, role filtering, and pages.
 * Role updates preserve at least one active administrator account.
 */
@RestController
@RequestMapping("/api/admin")
@Validated
public class AdminController {
    private final AdminService admin;

    public AdminController(AdminService admin) {
        this.admin = admin;
    }

    @GetMapping("/dashboard")
    public DashboardView dashboard() {
        // Return live summary counts and a short list of recent orders for the admin home screen.
        return admin.dashboard();
    }

    @GetMapping("/users")
    public AdminUserPage users(@RequestParam(required = false) String q,
                               @RequestParam(required = false) Role role,
                               @RequestParam(defaultValue = "0") @Min(0) int page,
                               @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        // Keep account browsing bounded and allow the admin UI to filter by role or text.
        return admin.users(q, role, page, size);
    }

    @PutMapping("/users/{id}/role")
    public AdminUserView changeRole(@PathVariable long id, @Valid @RequestBody UpdateRoleRequest request) {
        // Administrators can adjust account privileges without exposing credential fields.
        return admin.changeRole(id, request.role());
    }

    public record UpdateRoleRequest(@NotNull Role role) {}
}
