package com.shopfusion.dao;

import com.shopfusion.model.Cart;
import com.shopfusion.model.CartItem;
import com.shopfusion.model.ProductVariant;

import java.math.BigDecimal;
import java.util.List;

public interface CartDAO {

    Cart findActiveCartByUserId(Long userId);

    Long createCart(Long userId);

    CartItem findCartItem(Long cartId, Long variantId);

    CartItem findCartItemById(Long cartItemId);

    boolean addCartItem(Long cartId, Long variantId, int quantity, BigDecimal unitPrice);

    boolean updateCartItemQuantity(Long cartItemId, int quantity);

    boolean removeCartItem(Long cartItemId, Long cartId);

    boolean clearCart(Long cartId);

    List<CartItem> getCartItemsWithDetails(Long cartId);

    int getCartTotalQuantity(Long cartId);

    ProductVariant findVariantWithInventory(Long variantId);
}
