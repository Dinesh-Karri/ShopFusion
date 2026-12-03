package com.shopfusion.service;

import com.shopfusion.model.Order;

public class CheckoutResult {

    private final boolean success;
    private final String message;
    private final Order order;

    public CheckoutResult(boolean success, String message, Order order) {
        this.success = success;
        this.message = message;
        this.order = order;
    }

    public static CheckoutResult success(Order order) {
        return new CheckoutResult(true, "Order placed successfully.", order);
    }

    public static CheckoutResult failure(String message) {
        return new CheckoutResult(false, message, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Order getOrder() {
        return order;
    }
}
