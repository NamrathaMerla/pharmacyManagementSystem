package com.capg.pharma.orderservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/*
 * Order Class
 *
 * JPA entity representing a customer order.
 * An order contains one or more OrderItems. The total amount is calculated
 * at order placement time from medicine prices (snapshot).
 * Status transitions are managed by admins.
 * Stored in the orders table in order_db.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    private String customerEmail;

    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    private BigDecimal totalAmount;

    private String deliveryAddress;

    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    /*
     * OrderStatus Enum
     *
     * Possible lifecycle states for an order.
     *
     * Created By: Namratha
     * Date: 30-03-2026
     */
    public enum OrderStatus {
        /* Order placed, awaiting payment confirmation */
        PENDING,
        /* Payment received */
        PAID,
        /* Order packed and ready for dispatch */
        PACKED,
        /* Order dispatched for delivery */
        SHIPPED,
        /* Order delivered to customer */
        DELIVERED,
        /* Order cancelled */
        CANCELLED
    }

    /* Method: getId - Returns the order's primary key */
    public Long getId() { return id; }
    /* Method: setId - Sets the order's primary key */
    public void setId(Long id) { this.id = id; }
    /* Method: getCustomerId - Returns the ID of the customer who placed the order */
    public Long getCustomerId() { return customerId; }
    /* Method: setCustomerId - Sets the customer ID */
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    /* Method: getCustomerEmail - Returns the customer's email for notifications */
    public String getCustomerEmail() { return customerEmail; }
    /* Method: setCustomerEmail - Sets the customer's email */
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    /* Method: getStatus - Returns the current order status */
    public OrderStatus getStatus() { return status; }
    /* Method: setStatus - Sets the order status */
    public void setStatus(OrderStatus status) { this.status = status; }
    /* Method: getTotalAmount - Returns the total order amount */
    public BigDecimal getTotalAmount() { return totalAmount; }
    /* Method: setTotalAmount - Sets the total order amount */
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    /* Method: getDeliveryAddress - Returns the delivery address */
    public String getDeliveryAddress() { return deliveryAddress; }
    /* Method: setDeliveryAddress - Sets the delivery address */
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    /* Method: getCreatedAt - Returns the timestamp when the order was placed */
    public LocalDateTime getCreatedAt() { return createdAt; }
    /* Method: setCreatedAt - Sets the creation timestamp */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    /* Method: getItems - Returns the list of line items in this order */
    public List<OrderItem> getItems() { return items; }
    /* Method: setItems - Sets the list of line items */
    public void setItems(List<OrderItem> items) { this.items = items; }
}
