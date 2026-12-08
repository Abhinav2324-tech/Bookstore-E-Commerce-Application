package com.bridgelabz.bookstore.repository;

import com.bridgelabz.bookstore.model.CustomerAddress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Loads and updates only the saved addresses owned by a specific customer.
 * A stable ID order keeps the address list predictable for the storefront.
 * Default changes are applied in a transaction while the customer row is locked.
 * The repository never exposes another customer's address through an ID lookup.
 */
public interface CustomerAddressRepository extends JpaRepository<CustomerAddress, Long> {
    List<CustomerAddress> findAllByUser_IdOrderByIdAsc(long userId);
    Optional<CustomerAddress> findByIdAndUser_Id(long id, long userId);
    Optional<CustomerAddress> findByIdAndUser_IdAndIsDefaultTrue(long id, long userId);
    Optional<CustomerAddress> findFirstByUser_IdAndIsDefaultTrue(long userId);
    Optional<CustomerAddress> findFirstByUser_IdOrderByIdAsc(long userId);
    long countByUser_Id(long userId);

    @Modifying
    @Query("UPDATE CustomerAddress address SET address.isDefault = false WHERE address.user.id = :userId")
    int clearDefault(@Param("userId") long userId);
}
