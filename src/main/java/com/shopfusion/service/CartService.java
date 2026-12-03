package com.shopfusion.service;

import com.shopfusion.model.Cart;

public interface CartService {

    Cart getCartForUser(Long userId);

    CartOperationResult addToCart(Long userId, Long variantId, int quantity);

    CartOperationResult updateQuantity(Long userId, Long cartItemId, int newQuantity);

    CartOperationResult removeCartItem(Long userId, Long cartItemId);

    CartOperationResult clearCart(Long userId);

    int getCartItemCount(Long userId);
}
