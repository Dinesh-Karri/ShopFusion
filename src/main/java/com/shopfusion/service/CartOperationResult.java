package com.shopfusion.service;

import com.shopfusion.model.Cart;

public class CartOperationResult {

    private final boolean success;
    private final String message;
    private final Cart cart;

    public CartOperationResult(boolean success, String message, Cart cart) {
        this.success = success;
        this.message = message;
        this.cart = cart;
    }

    public static CartOperationResult success(String message, Cart cart) {
        return new CartOperationResult(true, message, cart);
    }

    public static CartOperationResult failure(String message) {
        return new CartOperationResult(false, message, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public Cart getCart() {
        return cart;
    }
}
