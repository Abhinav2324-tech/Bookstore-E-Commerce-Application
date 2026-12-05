package com.bridgelabz.bookstore.repository;

import com.bridgelabz.bookstore.model.Role;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Reads paginated account data and dashboard metrics across bookstore modules.
 * User search supports name and email with an optional role filter.
 * Summary values come from the same users, books, orders, and reviews tables used by APIs.
 * Recent order records are limited to a short, stable dashboard preview.
 */
@Repository
public class AdminRepository {
    private final JdbcClient sql;

    public AdminRepository(JdbcClient sql) {
        this.sql = sql;
    }

    public UserPage users(String search, Role role, int page, int size) {
        StringBuilder from = new StringBuilder(" FROM users WHERE 1 = 1");
        List<Object> filters = new ArrayList<>();
        String term = search == null || search.isBlank() ? null : search.strip().toLowerCase(Locale.ROOT);
        if (term != null) {
            from.append(" AND (LOWER(name) LIKE ? OR LOWER(email) LIKE ?)");
            String pattern = "%" + term + "%";
            filters.add(pattern);
            filters.add(pattern);
        }
        if (role != null) {
            from.append(" AND role = ?");
            filters.add(role.name());
        }
        long total = sql.sql("SELECT COUNT(*)" + from).params(filters.toArray()).query(Long.class).single();
        List<Object> pageParameters = new ArrayList<>(filters);
        pageParameters.add(size);
        pageParameters.add((long) page * size);
        List<AdminUserRow> content = sql.sql("""
                        SELECT id, name, email, role, phone_number, created_at
                        """ + from + " ORDER BY id ASC LIMIT ? OFFSET ?")
                .params(pageParameters.toArray()).query((row, index) -> new AdminUserRow(
                        row.getLong("id"), row.getString("name"), row.getString("email"),
                        Role.valueOf(row.getString("role")), row.getString("phone_number"),
                        row.getTimestamp("created_at").toLocalDateTime())).list();
        return new UserPage(content, page, size, total, (int) Math.ceil((double) total / size));
    }

    public Optional<AdminUserRow> user(long id) {
        return sql.sql("SELECT id, name, email, role, phone_number, created_at FROM users WHERE id = ?")
                .param(id).query((row, index) -> new AdminUserRow(row.getLong("id"), row.getString("name"),
                        row.getString("email"), Role.valueOf(row.getString("role")), row.getString("phone_number"),
                        row.getTimestamp("created_at").toLocalDateTime())).optional();
    }

    public DashboardCounts dashboard() {
        // Aggregate values in one query so the dashboard overview is internally consistent.
        return sql.sql("""
                SELECT
                    (SELECT COUNT(*) FROM users WHERE role = 'USER') AS customers,
                    (SELECT COUNT(*) FROM users WHERE role = 'ADMIN') AS administrators,
                    (SELECT COUNT(*) FROM books) AS books,
                    (SELECT COALESCE(SUM(stock_quantity), 0) FROM books) AS inventory_units,
                    (SELECT COUNT(*) FROM customer_orders) AS orders,
                    (SELECT COUNT(*) FROM customer_orders WHERE status = 'PENDING') AS pending_orders,
                    (SELECT COUNT(*) FROM feedback) AS reviews,
                    (SELECT COALESCE(SUM(total), 0) FROM customer_orders WHERE status <> 'CANCELLED') AS revenue
                """).query((row, index) -> new DashboardCounts(
                row.getLong("customers"), row.getLong("administrators"), row.getLong("books"),
                row.getLong("inventory_units"), row.getLong("orders"), row.getLong("pending_orders"),
                row.getLong("reviews"), row.getBigDecimal("revenue"))).single();
    }

    public List<RecentOrder> recentOrders(int limit) {
        // Order by timestamp and ID so ties return in a deterministic order.
        return sql.sql("""
                SELECT o.id, u.name AS customer_name, o.status, o.total, o.created_at
                FROM customer_orders o JOIN users u ON u.id = o.user_id
                ORDER BY o.created_at DESC, o.id DESC LIMIT ?
                """).param(limit).query((row, index) -> new RecentOrder(row.getLong("id"),
                row.getString("customer_name"), row.getString("status"), row.getBigDecimal("total"),
                row.getTimestamp("created_at").toLocalDateTime())).list();
    }

    public record AdminUserRow(long id, String name, String email, Role role, String phoneNumber,
                               LocalDateTime createdAt) {}
    public record UserPage(List<AdminUserRow> content, int page, int size, long totalElements, int totalPages) {}
    public record DashboardCounts(long customers, long administrators, long books, long inventoryUnits,
                                  long orders, long pendingOrders, long reviews, BigDecimal revenue) {}
    public record RecentOrder(long id, String customerName, String status, BigDecimal total,
                              LocalDateTime createdAt) {}
}
