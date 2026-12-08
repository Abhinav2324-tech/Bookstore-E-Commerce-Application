package com.bridgelabz.bookstore.model;

/**
 * Lists the states an order can have from checkout through delivery.
 * Processing states move forward and delivered or cancelled orders are terminal.
 * Customers may request cancellation only while an order is pending.
 * Administrators perform later fulfillment transitions.
 */
public enum OrderStatus {
    PENDING,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED
}
