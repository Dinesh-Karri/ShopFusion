package com.shopfusion.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Domain entity representing a customer payment record.
 * Directly maps to the `payments` database table.
 */
public class Payment {

    // Providers
    public static final String PROVIDER_RAZORPAY = "RAZORPAY";

    // Payment Methods (matching MySQL ENUM)
    public static final String METHOD_UPI = "UPI";
    public static final String METHOD_CARD = "CARD";
    public static final String METHOD_NETBANKING = "NETBANKING";
    public static final String METHOD_WALLET = "WALLET";
    public static final String METHOD_COD = "COD";

    // Payment Statuses (matching MySQL ENUM)
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";
    public static final String STATUS_REFUNDED = "REFUNDED";

    private Long id;
    private Long orderId;
    private String provider = PROVIDER_RAZORPAY;
    private String paymentMethod;
    private String transactionId;
    private BigDecimal amount = BigDecimal.ZERO;
    private String currency = "INR";
    private String status = STATUS_PENDING;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Payment() {
    }

    public Payment(Long orderId, String provider, String paymentMethod,
                   BigDecimal amount, String currency, String status) {
        this.orderId = orderId;
        this.provider = provider != null ? provider : PROVIDER_RAZORPAY;
        this.paymentMethod = paymentMethod;
        this.amount = amount != null ? amount : BigDecimal.ZERO;
        this.currency = currency != null ? currency : "INR";
        this.status = status != null ? status : STATUS_PENDING;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount != null ? amount : BigDecimal.ZERO;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isSuccessful() {
        return STATUS_SUCCESS.equalsIgnoreCase(this.status);
    }

    public boolean isPending() {
        return STATUS_PENDING.equalsIgnoreCase(this.status);
    }

    public boolean isFailed() {
        return STATUS_FAILED.equalsIgnoreCase(this.status);
    }

    public String getFormattedAmount() {
        if (amount == null) return "0";
        return NumberFormat.getIntegerInstance(new Locale("en", "IN")).format(amount);
    }

    public String getFormattedPaidAt() {
        if (paidAt == null) return "";
        return paidAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
    }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", provider='" + provider + '\'' +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", transactionId='" + transactionId + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", status='" + status + '\'' +
                ", paidAt=" + paidAt +
                ", createdAt=" + createdAt +
                '}';
    }
}
