package com.bridgelabz.bookstore.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Stores a shipping destination owned by one authenticated bookstore customer.
 * A customer may save multiple addresses and select one as the checkout default.
 * Address ownership is enforced in repository queries as well as by the foreign key.
 * Delivery instructions remain optional and are returned only to the owning customer.
 */
@Entity
@Table(name = "customer_addresses")
public class CustomerAddress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private BookstoreUser user;

    @Column(nullable = false, length = 60)
    private String label;

    @Column(name = "recipient_name", nullable = false, length = 100)
    private String recipientName;

    @Column(name = "phone_number", nullable = false, length = 20)
    private String phoneNumber;

    @Column(name = "address_line1", nullable = false, length = 200)
    private String addressLine1;

    @Column(name = "address_line2", length = 200)
    private String addressLine2;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(name = "state_or_region", nullable = false, length = 100)
    private String stateOrRegion;

    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(name = "delivery_instructions", length = 300)
    private String deliveryInstructions;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault;

    protected CustomerAddress() {}

    public CustomerAddress(BookstoreUser user, String label, String recipientName, String phoneNumber,
                           String addressLine1, String addressLine2, String city, String stateOrRegion,
                           String postalCode, String country, String deliveryInstructions, boolean isDefault) {
        this.user = user;
        update(label, recipientName, phoneNumber, addressLine1, addressLine2, city, stateOrRegion,
                postalCode, country, deliveryInstructions);
        this.isDefault = isDefault;
    }

    public Long getId() { return id; }
    public String getLabel() { return label; }
    public String getRecipientName() { return recipientName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAddressLine1() { return addressLine1; }
    public String getAddressLine2() { return addressLine2; }
    public String getCity() { return city; }
    public String getStateOrRegion() { return stateOrRegion; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }
    public String getDeliveryInstructions() { return deliveryInstructions; }
    public boolean isDefault() { return isDefault; }

    public void update(String label, String recipientName, String phoneNumber, String addressLine1,
                       String addressLine2, String city, String stateOrRegion, String postalCode,
                       String country, String deliveryInstructions) {
        // Reuse normalization rules so create and edit requests persist the same shape.
        this.label = label;
        this.recipientName = recipientName;
        this.phoneNumber = phoneNumber;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.stateOrRegion = stateOrRegion;
        this.postalCode = postalCode;
        this.country = country;
        this.deliveryInstructions = deliveryInstructions;
    }

    public void markDefault(boolean isDefault) {
        // The service updates competing rows in the same transaction before selecting a default.
        this.isDefault = isDefault;
    }
}
