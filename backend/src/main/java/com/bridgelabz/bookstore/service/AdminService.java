package com.bridgelabz.bookstore.service;

import com.bridgelabz.bookstore.model.BookstoreUser;
import com.bridgelabz.bookstore.model.Role;
import com.bridgelabz.bookstore.repository.AdminRepository;
import com.bridgelabz.bookstore.repository.AdminRepository.AdminUserRow;
import com.bridgelabz.bookstore.repository.AdminRepository.DashboardCounts;
import com.bridgelabz.bookstore.repository.AdminRepository.RecentOrder;
import com.bridgelabz.bookstore.repository.AdminRepository.UserPage;
import com.bridgelabz.bookstore.repository.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Provides administrator account controls and bookstore dashboard summaries.
 * Account role changes lock the target user before checking the admin safeguard.
 * User lists are paginated and omit passwords and other credential fields.
 * Dashboard metrics combine live counts and revenue from the existing modules.
 */
@Service
public class AdminService {
    private final AdminRepository adminData;
    private final UserRepository users;

    public AdminService(AdminRepository adminData, UserRepository users) {
        this.adminData = adminData;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public AdminUserPage users(String search, Role role, int page, int size) {
        // The repository returns only safe account fields in a stable paginated view.
        UserPage result = adminData.users(search, role, page, size);
        return new AdminUserPage(result.content().stream().map(AdminUserView::from).toList(), page, size,
                result.totalElements(), result.totalPages());
    }

    @Transactional
    public AdminUserView changeRole(long userId, Role role) {
        // Serialize role edits on one stable row before checking the last-admin constraint.
        users.lockRoleUpdates().orElseThrow(() -> new ResponseStatusException(
                HttpStatus.CONFLICT, "An administrator cannot be assigned before an account exists."));
        BookstoreUser user = users.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found."));
        if (user.getRole() == Role.ADMIN && role == Role.USER && users.countByRole(Role.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The last administrator cannot be removed.");
        }
        // The database row is already locked, so concurrent changes cannot remove every administrator.
        user.changeRole(role);
        users.saveAndFlush(user);
        return adminData.user(userId).map(AdminUserView::from).orElseThrow();
    }

    @Transactional(readOnly = true)
    public DashboardView dashboard() {
        DashboardCounts counts = adminData.dashboard();
        // Keep the initial dashboard response compact while showing the newest order activity.
        return new DashboardView(counts.customers(), counts.administrators(), counts.books(),
                counts.inventoryUnits(), counts.orders(), counts.pendingOrders(), counts.reviews(),
                counts.revenue(), adminData.recentOrders(5));
    }

    public record AdminUserView(long id, String name, String email, Role role, String phoneNumber,
                                java.time.LocalDateTime createdAt) {
        static AdminUserView from(AdminUserRow user) {
            return new AdminUserView(user.id(), user.name(), user.email(), user.role(),
                    user.phoneNumber(), user.createdAt());
        }
    }

    public record AdminUserPage(List<AdminUserView> content, int page, int size,
                                long totalElements, int totalPages) {}

    public record DashboardView(long totalCustomers, long totalAdministrators, long totalBooks,
                                long inventoryUnits, long totalOrders, long pendingOrders,
                                long totalReviews, java.math.BigDecimal revenue,
                                List<RecentOrder> recentOrders) {}
}
