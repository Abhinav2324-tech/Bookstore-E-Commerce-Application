package com.bridgelabz.bookstore.repository;

import com.bridgelabz.bookstore.model.CustomerOrder;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Persists customer orders and provides paged history reads.
 * Customer lookup methods include the owner ID to isolate order records.
 * Mutating operations lock the order row before applying status transitions.
 * Administrators receive a separate paged view across all customer orders.
 */
public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    Optional<CustomerOrder> findByIdAndUser_Id(long id, long userId);
    Page<CustomerOrder> findAllByUser_Id(long userId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM CustomerOrder o WHERE o.id = :id")
    Optional<CustomerOrder> findByIdForUpdate(@Param("id") long id);
}
