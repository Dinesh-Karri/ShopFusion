package com.shopfusion.util;

/**
 * Immutable response model for a server-to-server Razorpay refund request.
 *
 * Maps fields returned from POST /v1/payments/{payment_id}/refund:
 * - id         : Razorpay refund ID (e.g. rfnd_...)
 * - paymentId  : Razorpay payment ID refunded (e.g. pay_...)
 * - amount     : Refund amount in paise
 * - currency   : Currency code (e.g. INR)
 * - status     : Refund status (processed, pending, failed)
 *
 * SECURITY: Raw response bodies and API secrets are never logged.
 */
public class RazorpayRefundResponse {

    private final String id;
    private final String paymentId;
    private final long amount;
    private final String currency;
    private final String status;

    public RazorpayRefundResponse(String id, String paymentId, long amount, String currency, String status) {
        this.id = id;
        this.paymentId = paymentId;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }

    public boolean isSuccessful() {
        return "processed".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "RazorpayRefundResponse{" +
                "id='" + id + '\'' +
                ", paymentId='" + paymentId + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
