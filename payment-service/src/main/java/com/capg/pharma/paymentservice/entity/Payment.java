package com.capg.pharma.paymentservice.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/*
 * Payment Class
 *
 * JPA entity representing a payment transaction.
 * Each payment is linked to an order ID (logical FK to order_db).
 * Transaction IDs are generated internally using UUID.
 * Stored in the payments table in payment_db.
 *
 * Created By: Namratha
 * Date: 30-03-2026
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private BigDecimal amount;

    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status = PaymentStatus.PENDING;

    private String transactionId;

    private LocalDateTime createdAt = LocalDateTime.now();

    /*
     * PaymentStatus Enum
     *
     * Possible states for a payment transaction.
     *
     * Created By: Namratha
     * Date: 30-03-2026
     */
    public enum PaymentStatus {
        /* Payment initiated but not yet confirmed */
        PENDING,
        /* Payment successfully processed */
        SUCCESS,
        /* Payment failed */
        FAILED
    }

    /* Method: getId - Returns the payment's primary key */
    public Long getId() { return id; }
    /* Method: setId - Sets the payment's primary key */
    public void setId(Long id) { this.id = id; }
    /* Method: getOrderId - Returns the order ID this payment is for */
    public Long getOrderId() { return orderId; }
    /* Method: setOrderId - Sets the order ID */
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    /* Method: getCustomerId - Returns the customer ID who made the payment */
    public Long getCustomerId() { return customerId; }
    /* Method: setCustomerId - Sets the customer ID */
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    /* Method: getAmount - Returns the payment amount */
    public BigDecimal getAmount() { return amount; }
    /* Method: setAmount - Sets the payment amount */
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    /* Method: getPaymentMethod - Returns the payment method (e.g. CARD, UPI) */
    public String getPaymentMethod() { return paymentMethod; }
    /* Method: setPaymentMethod - Sets the payment method */
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    /* Method: getStatus - Returns the current payment status */
    public PaymentStatus getStatus() { return status; }
    /* Method: setStatus - Sets the payment status */
    public void setStatus(PaymentStatus status) { this.status = status; }
    /* Method: getTransactionId - Returns the unique transaction identifier */
    public String getTransactionId() { return transactionId; }
    /* Method: setTransactionId - Sets the transaction identifier */
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    /* Method: getCreatedAt - Returns the timestamp when the payment was processed */
    public LocalDateTime getCreatedAt() { return createdAt; }
    /* Method: setCreatedAt - Sets the creation timestamp */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
