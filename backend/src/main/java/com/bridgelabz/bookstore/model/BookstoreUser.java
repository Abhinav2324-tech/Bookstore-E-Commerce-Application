package com.bridgelabz.bookstore.model;

import jakarta.persistence.*;

/**
 * Stores the account identity shared by the bookstore modules.
 * Email is the unique login name and is normalized before storage.
 * The password field contains a BCrypt hash for credential checks.
 * An optimistic version prevents simultaneous updates from silently overwriting each other.
 */
@Entity
@Table(name = "users")
public class BookstoreUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private long version;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "password", nullable = false, length = 60)
    private String passwordHash;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "delivery_preference", length = 120)
    private String deliveryPreference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Role role;

    protected BookstoreUser() {
        // JPA uses this constructor to load persisted accounts.
    }

    public BookstoreUser(String name, String email, String passwordHash) {
        // New accounts begin with customer privileges.
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = Role.USER;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getDeliveryPreference() { return deliveryPreference; }
    public Role getRole() { return role; }

    public void rename(String name) {
        // Profile editing changes the display name and preserves the login identity.
        this.name = name;
    }

    public void updateContactDetails(String name, String phoneNumber, String deliveryPreference) {
        // Keep optional contact fields on the same authenticated customer profile.
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.deliveryPreference = deliveryPreference;
    }

    public void changePasswordHash(String passwordHash) {
        // The service verifies the previous password before replacing its hash.
        this.passwordHash = passwordHash;
    }

    public void changeRole(Role role) {
        // Role assignment is restricted to the authenticated administrator API.
        this.role = role;
    }
}
