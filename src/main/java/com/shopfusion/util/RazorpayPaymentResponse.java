package com.shopfusion.util;

/**
 * Immutable response model for a server-to-server Razorpay payment fetch.
 *
 * Maps only the fields required for verification from GET /v1/payments/{payment_id}:
 * - id          : Razorpay payment ID
 * - order_id    : Razorpay order ID
 * - status      : Payment status (e.g. captured, authorized, failed)
 * - amount      : Amount in paise (smallest currency unit)
 * - currency    : Currency code (e.g. INR)
 * - captured    : Whether the payment has been captured
 * - method      : Payment method used (e.g. upi, card, netbanking, wallet)
 *
 * SECURITY: Raw gateway responses are NEVER logged or exposed to browser.
 */
public class RazorpayPaymentResponse {

    private final String id;
    private final String orderId;
    private final String status;
    private final long amount;
    private final String currency;
    private final boolean captured;
    private final String method;

    public RazorpayPaymentResponse(String id, String orderId, String status,
                                    long amount, String currency, boolean captured,
                                    String method) {
        this.id = id;
        this.orderId = orderId;
        this.status = status;
        this.amount = amount;
        this.currency = currency;
        this.captured = captured;
        this.method = method;
    }

    public String getId() {
        return id;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isCaptured() {
        return captured;
    }

    public String getMethod() {
        return method;
    }

    /**
     * Returns true if the payment has been fully captured and is in the 'captured' state.
     */
    public boolean isFullyCaptured() {
        return captured && "captured".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        // SECURITY: Only safe fields are included. No sensitive data.
        return "RazorpayPaymentResponse{" +
                "id='" + id + '\'' +
                ", orderId='" + orderId + '\'' +
                ", status='" + status + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", captured=" + captured +
                ", method='" + method + '\'' +
                '}';
    }
}
