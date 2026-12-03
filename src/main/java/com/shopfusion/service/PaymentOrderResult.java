package com.shopfusion.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Result DTO returned upon initiating an online payment order.
 */
public class PaymentOrderResult {

    private final boolean success;
    private final String message;
    private final String keyId;
    private final String razorpayOrderId;
    private final long amountInPaise;
    private final String currency;
    private final String orderNumber;
    private final Long paymentId;
    private final Long orderId;

    private PaymentOrderResult(boolean success, String message, String keyId, String razorpayOrderId,
                               long amountInPaise, String currency, String orderNumber, Long paymentId, Long orderId) {
        this.success = success;
        this.message = message;
        this.keyId = keyId;
        this.razorpayOrderId = razorpayOrderId;
        this.amountInPaise = amountInPaise;
        this.currency = currency;
        this.orderNumber = orderNumber;
        this.paymentId = paymentId;
        this.orderId = orderId;
    }

    public static PaymentOrderResult success(String keyId, String razorpayOrderId, long amountInPaise,
                                             String currency, String orderNumber, Long paymentId, Long orderId) {
        return new PaymentOrderResult(true, "Payment order created successfully.", keyId, razorpayOrderId,
                amountInPaise, currency, orderNumber, paymentId, orderId);
    }

    public static PaymentOrderResult failure(String message) {
        return new PaymentOrderResult(false, message, null, null, 0, null, null, null, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getKeyId() {
        return keyId;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public long getAmountInPaise() {
        return amountInPaise;
    }

    public BigDecimal getAmountInRupees() {
        return BigDecimal.valueOf(amountInPaise).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public String getCurrency() {
        return currency;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public Long getOrderId() {
        return orderId;
    }
}
