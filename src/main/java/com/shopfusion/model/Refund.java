package com.shopfusion.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain entity representing a customer payment refund.
 * Directly maps to the `refunds` database table.
 */
public class Refund {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    private Long id;
    private Long paymentId;
    private Long orderId;
    private BigDecimal amount = BigDecimal.ZERO;
    private String reason;
    private String refundTransactionId;
    private String status = STATUS_PENDING;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Refund() {
    }

    public Refund(Long paymentId, Long orderId, BigDecimal amount, String reason, String status) {
        this.paymentId = paymentId;
        this.orderId = orderId;
        this.amount = amount != null ? amount : BigDecimal.ZERO;
        this.reason = reason;
        this.status = status != null ? status : STATUS_PENDING;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(Long paymentId) {
        this.paymentId = paymentId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount != null ? amount : BigDecimal.ZERO;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getRefundTransactionId() {
        return refundTransactionId;
    }

    public void setRefundTransactionId(String refundTransactionId) {
        this.refundTransactionId = refundTransactionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public boolean isSuccessful() {
        return STATUS_SUCCESS.equalsIgnoreCase(this.status);
    }

    public boolean isPending() {
        return STATUS_PENDING.equalsIgnoreCase(this.status);
    }

    public boolean isProcessing() {
        return STATUS_PROCESSING.equalsIgnoreCase(this.status);
    }

    public boolean isFailed() {
        return STATUS_FAILED.equalsIgnoreCase(this.status);
    }

    @Override
    public String toString() {
        return "Refund{" +
                "id=" + id +
                ", paymentId=" + paymentId +
                ", orderId=" + orderId +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", refundTransactionId='" + refundTransactionId + '\'' +
                ", createdAt=" + createdAt +
                ", completedAt=" + completedAt +
                '}';
    }
}
