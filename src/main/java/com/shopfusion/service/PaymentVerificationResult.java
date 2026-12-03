package com.shopfusion.service;

/**
 * Result DTO returned upon verifying a payment response from Razorpay Checkout.
 */
public class PaymentVerificationResult {

    private final boolean success;
    private final String message;
    private final String orderNumber;
    private final Long orderId;
    private final Long paymentId;
    private final String transactionId;
    private final boolean alreadyProcessed;

    private PaymentVerificationResult(boolean success, String message, String orderNumber,
                                      Long orderId, Long paymentId, String transactionId,
                                      boolean alreadyProcessed) {
        this.success = success;
        this.message = message;
        this.orderNumber = orderNumber;
        this.orderId = orderId;
        this.paymentId = paymentId;
        this.transactionId = transactionId;
        this.alreadyProcessed = alreadyProcessed;
    }

    public static PaymentVerificationResult success(String orderNumber, Long orderId, Long paymentId,
                                                    String transactionId, boolean alreadyProcessed, String message) {
        return new PaymentVerificationResult(true, message, orderNumber, orderId, paymentId, transactionId, alreadyProcessed);
    }

    public static PaymentVerificationResult failure(String message) {
        return new PaymentVerificationResult(false, message, null, null, null, null, false);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public boolean isAlreadyProcessed() {
        return alreadyProcessed;
    }
}
