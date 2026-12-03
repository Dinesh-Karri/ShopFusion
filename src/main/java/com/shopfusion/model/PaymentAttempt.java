package com.shopfusion.model;

import java.time.LocalDateTime;

/**
 * Domain entity representing an individual payment attempt.
 * Directly maps to the `payment_attempts` database table.
 *
 * SECURITY NOTE:
 * providerSignature is sensitive cryptographic verification data.
 * It is never exposed in toString() or logged.
 */
public class PaymentAttempt {

    // Payment Attempt Statuses (matching MySQL ENUM)
    public static final String STATUS_CREATED = "CREATED";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    private Long id;
    private Long paymentId;
    private String providerOrderId;
    private String providerPaymentId;
    private String providerSignature;
    private String status = STATUS_CREATED;
    private String errorCode;
    private String errorMessage;
    private LocalDateTime createdAt;

    public PaymentAttempt() {
    }

    public PaymentAttempt(Long paymentId, String providerOrderId, String status) {
        this.paymentId = paymentId;
        this.providerOrderId = providerOrderId;
        this.status = status != null ? status : STATUS_CREATED;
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

    public String getProviderOrderId() {
        return providerOrderId;
    }

    public void setProviderOrderId(String providerOrderId) {
        this.providerOrderId = providerOrderId;
    }

    public String getProviderPaymentId() {
        return providerPaymentId;
    }

    public void setProviderPaymentId(String providerPaymentId) {
        this.providerPaymentId = providerPaymentId;
    }

    public String getProviderSignature() {
        return providerSignature;
    }

    public void setProviderSignature(String providerSignature) {
        this.providerSignature = providerSignature;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isSuccessful() {
        return STATUS_SUCCESS.equalsIgnoreCase(this.status);
    }

    @Override
    public String toString() {
        // SECURITY: providerSignature is deliberately omitted
        return "PaymentAttempt{" +
                "id=" + id +
                ", paymentId=" + paymentId +
                ", providerOrderId='" + providerOrderId + '\'' +
                ", providerPaymentId='" + providerPaymentId + '\'' +
                ", status='" + status + '\'' +
                ", errorCode='" + errorCode + '\'' +
                ", errorMessage='" + errorMessage + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
