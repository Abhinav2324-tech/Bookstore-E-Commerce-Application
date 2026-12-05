package com.bridgelabz.bookstore.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores a customer order and an immutable snapshot of its delivery destination.
 * Item prices and titles are captured at checkout so later catalog edits do not alter history.
 * The parent row is locked when cancellation or status transitions are applied.
 * Child order items are saved and removed with their parent record.
 */
@Entity
@Table(name = "customer_orders")
public class CustomerOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private BookstoreUser user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total;

    @Column(name = "shipping_label", nullable = false, length = 60)
    private String shippingLabel;
    @Column(name = "shipping_recipient_name", nullable = false, length = 100)
    private String shippingRecipientName;
    @Column(name = "shipping_phone_number", nullable = false, length = 20)
    private String shippingPhoneNumber;
    @Column(name = "shipping_address_line1", nullable = false, length = 200)
    private String shippingAddressLine1;
    @Column(name = "shipping_address_line2", length = 200)
    private String shippingAddressLine2;
    @Column(name = "shipping_city", nullable = false, length = 100)
    private String shippingCity;
    @Column(name = "shipping_state_or_region", nullable = false, length = 100)
    private String shippingStateOrRegion;
    @Column(name = "shipping_postal_code", nullable = false, length = 20)
    private String shippingPostalCode;
    @Column(name = "shipping_country", nullable = false, length = 100)
    private String shippingCountry;
    @Column(name = "shipping_delivery_instructions", length = 300)
    private String shippingDeliveryInstructions;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CustomerOrderItem> items = new ArrayList<>();

    protected CustomerOrder() {}

    public CustomerOrder(BookstoreUser user, CustomerAddress address, BigDecimal total) {
        this.user = user;
        this.total = total;
        this.shippingLabel = address.getLabel();
        this.shippingRecipientName = address.getRecipientName();
        this.shippingPhoneNumber = address.getPhoneNumber();
        this.shippingAddressLine1 = address.getAddressLine1();
        this.shippingAddressLine2 = address.getAddressLine2();
        this.shippingCity = address.getCity();
        this.shippingStateOrRegion = address.getStateOrRegion();
        this.shippingPostalCode = address.getPostalCode();
        this.shippingCountry = address.getCountry();
        this.shippingDeliveryInstructions = address.getDeliveryInstructions();
    }

    @PrePersist
    void createTimestamps() {
        // Keep order dates consistent across H2 and MySQL database defaults.
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void updateTimestamp() {
        updatedAt = LocalDateTime.now();
    }

    public void addItem(String productId, String title, BigDecimal price, int quantity) {
        items.add(new CustomerOrderItem(this, productId, title, price, quantity));
    }

    public void changeStatus(OrderStatus status) { this.status = status; }

    public Long getId() { return id; }
    public BookstoreUser getUser() { return user; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public String getShippingLabel() { return shippingLabel; }
    public String getShippingRecipientName() { return shippingRecipientName; }
    public String getShippingPhoneNumber() { return shippingPhoneNumber; }
    public String getShippingAddressLine1() { return shippingAddressLine1; }
    public String getShippingAddressLine2() { return shippingAddressLine2; }
    public String getShippingCity() { return shippingCity; }
    public String getShippingStateOrRegion() { return shippingStateOrRegion; }
    public String getShippingPostalCode() { return shippingPostalCode; }
    public String getShippingCountry() { return shippingCountry; }
    public String getShippingDeliveryInstructions() { return shippingDeliveryInstructions; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<CustomerOrderItem> getItems() { return List.copyOf(items); }
}
