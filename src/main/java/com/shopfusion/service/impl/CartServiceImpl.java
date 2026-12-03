package com.shopfusion.service.impl;

import com.shopfusion.dao.CartDAO;
import com.shopfusion.dao.impl.CartDAOImpl;
import com.shopfusion.model.Cart;
import com.shopfusion.model.CartItem;
import com.shopfusion.model.ProductVariant;
import com.shopfusion.service.CartOperationResult;
import com.shopfusion.service.CartService;

import java.math.BigDecimal;
import java.util.List;

public class CartServiceImpl implements CartService {

    private final CartDAO cartDAO;

    public CartServiceImpl() {
        this.cartDAO = new CartDAOImpl();
    }

    public CartServiceImpl(CartDAO cartDAO) {
        this.cartDAO = cartDAO;
    }

    @Override
    public Cart getCartForUser(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }

        Cart cart = cartDAO.findActiveCartByUserId(userId);
        if (cart == null) {
            Long newCartId = cartDAO.createCart(userId);
            if (newCartId != null) {
                cart = cartDAO.findActiveCartByUserId(userId);
            }
        }

        if (cart != null) {
            List<CartItem> items = cartDAO.getCartItemsWithDetails(cart.getId());
            cart.setItems(items);
        }

        return cart;
    }

    @Override
    public CartOperationResult addToCart(Long userId, Long variantId, int quantity) {
        if (userId == null || userId <= 0) {
            return CartOperationResult.failure("Please sign in to add products to your cart.");
        }
        if (variantId == null || variantId <= 0) {
            return CartOperationResult.failure("Invalid product variant selected.");
        }
        if (quantity <= 0) {
            return CartOperationResult.failure("Quantity must be at least 1.");
        }

        ProductVariant variant = cartDAO.findVariantWithInventory(variantId);
        if (variant == null) {
            return CartOperationResult.failure("The requested product option does not exist.");
        }
        if (!"ACTIVE".equalsIgnoreCase(variant.getStatus())) {
            return CartOperationResult.failure("This product option is currently unavailable.");
        }

        int available = variant.getAvailableQuantity();
        if (available <= 0) {
            return CartOperationResult.failure("Sorry, this item is out of stock.");
        }

        Cart cart = getCartForUser(userId);
        if (cart == null) {
            return CartOperationResult.failure("Could not initialize customer cart.");
        }

        CartItem existingItem = cartDAO.findCartItem(cart.getId(), variantId);
        if (existingItem != null) {
            int combinedQuantity = existingItem.getQuantity() + quantity;
            if (combinedQuantity > available) {
                return CartOperationResult.failure("Cannot add " + quantity + " more. Only " + available
                        + " available in stock (you already have " + existingItem.getQuantity() + " in your bag).");
            }
            boolean updated = cartDAO.updateCartItemQuantity(existingItem.getId(), combinedQuantity);
            if (!updated) {
                return CartOperationResult.failure("Failed to update cart item quantity.");
            }
        } else {
            if (quantity > available) {
                return CartOperationResult.failure("Cannot add " + quantity + " items. Only " + available + " available in stock.");
            }
            BigDecimal unitPrice = (variant.getDiscountPrice() != null && variant.getDiscountPrice().compareTo(BigDecimal.ZERO) > 0)
                    ? variant.getDiscountPrice()
                    : variant.getPrice();

            boolean added = cartDAO.addCartItem(cart.getId(), variantId, quantity, unitPrice);
            if (!added) {
                return CartOperationResult.failure("Failed to add item to your bag.");
            }
        }

        Cart refreshedCart = getCartForUser(userId);
        return CartOperationResult.success("Product added to your bag.", refreshedCart);
    }

    @Override
    public CartOperationResult updateQuantity(Long userId, Long cartItemId, int newQuantity) {
        if (userId == null || userId <= 0) {
            return CartOperationResult.failure("Authentication required.");
        }
        if (cartItemId == null || cartItemId <= 0) {
            return CartOperationResult.failure("Invalid cart item.");
        }
        if (newQuantity < 1) {
            return CartOperationResult.failure("Quantity must be at least 1.");
        }

        Cart cart = getCartForUser(userId);
        if (cart == null) {
            return CartOperationResult.failure("Active cart not found.");
        }

        CartItem item = cartDAO.findCartItemById(cartItemId);
        if (item == null || !item.getCartId().equals(cart.getId())) {
            return CartOperationResult.failure("Item does not belong to your cart.");
        }

        ProductVariant variant = cartDAO.findVariantWithInventory(item.getVariantId());
        if (variant == null) {
            return CartOperationResult.failure("Product variant not found.");
        }
        if (!"ACTIVE".equalsIgnoreCase(variant.getStatus())) {
            return CartOperationResult.failure("This item is currently unavailable.");
        }

        int available = variant.getAvailableQuantity();
        if (newQuantity > available) {
            return CartOperationResult.failure("Requested quantity exceeds available stock (" + available + " available).");
        }

        boolean updated = cartDAO.updateCartItemQuantity(cartItemId, newQuantity);
        if (!updated) {
            return CartOperationResult.failure("Could not update item quantity.");
        }

        Cart refreshedCart = getCartForUser(userId);
        return CartOperationResult.success("Cart updated.", refreshedCart);
    }

    @Override
    public CartOperationResult removeCartItem(Long userId, Long cartItemId) {
        if (userId == null || userId <= 0 || cartItemId == null) {
            return CartOperationResult.failure("Invalid request.");
        }

        Cart cart = getCartForUser(userId);
        if (cart == null) {
            return CartOperationResult.failure("Active cart not found.");
        }

        CartItem item = cartDAO.findCartItemById(cartItemId);
        if (item == null || !item.getCartId().equals(cart.getId())) {
            return CartOperationResult.failure("Item does not belong to your cart.");
        }

        boolean removed = cartDAO.removeCartItem(cartItemId, cart.getId());
        if (!removed) {
            return CartOperationResult.failure("Could not remove item from cart.");
        }

        Cart refreshedCart = getCartForUser(userId);
        return CartOperationResult.success("Item removed from your bag.", refreshedCart);
    }

    @Override
    public CartOperationResult clearCart(Long userId) {
        if (userId == null || userId <= 0) {
            return CartOperationResult.failure("Authentication required.");
        }

        Cart cart = getCartForUser(userId);
        if (cart != null) {
            cartDAO.clearCart(cart.getId());
        }

        Cart refreshedCart = getCartForUser(userId);
        return CartOperationResult.success("Your shopping bag has been cleared.", refreshedCart);
    }

    @Override
    public int getCartItemCount(Long userId) {
        if (userId == null || userId <= 0) {
            return 0;
        }

        Cart cart = cartDAO.findActiveCartByUserId(userId);
        if (cart == null) {
            return 0;
        }

        return cartDAO.getCartTotalQuantity(cart.getId());
    }
}
