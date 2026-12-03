package com.shopfusion.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Encapsulates the response from Razorpay's POST /v1/orders API.
 */
public class RazorpayOrderResponse {

    private final String id;
    private final long amount; // in paise
    private final String currency;
    private final String receipt;
    private final String status;

    public RazorpayOrderResponse(String id, long amount, String currency, String receipt, String status) {
        this.id = id;
        this.amount = amount;
        this.currency = currency != null ? currency : "INR";
        this.receipt = receipt;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getReceipt() {
        return receipt;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getInrAmount() {
        return BigDecimal.valueOf(amount).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String toString() {
        return "RazorpayOrderResponse{" +
                "id='" + id + '\'' +
                ", amount=" + amount +
                ", currency='" + currency + '\'' +
                ", receipt='" + receipt + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
