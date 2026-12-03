package com.shopfusion.service;

import com.shopfusion.model.Wishlist;
import com.shopfusion.model.WishlistItem;

import java.util.List;

/**
 * Service interface for customer Wishlist operations.
 */
public interface WishlistService {

    /**
     * Retrieves the user's primary wishlist, or creates it atomically if not present.
     *
     * @param userId Customer user ID
     * @return Primary Wishlist entity
     */
    Wishlist getOrCreateWishlist(Long userId);

    /**
     * Retrieves all wishlisted items for the customer with enriched product metadata.
     *
     * @param userId Customer user ID
     * @return List of WishlistItem entities
     */
    List<WishlistItem> getWishlistItems(Long userId);

    /**
     * Checks if a product is in the customer's wishlist.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return true if the item is wishlisted, false otherwise
     */
    boolean isProductInWishlist(Long userId, Long productId);

    /**
     * Adds a product to the customer's wishlist.
     * Validates user ID, product ID, and product existence.
     * Handles duplicate additions gracefully and idempotently.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return WishlistOperationResult
     */
    WishlistOperationResult addProduct(Long userId, Long productId);

    /**
     * Removes a product from the customer's wishlist ensuring strict server-side ownership.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return WishlistOperationResult
     */
    WishlistOperationResult removeProduct(Long userId, Long productId);

    /**
     * Retrieves the count of items in the customer's wishlist.
     *
     * @param userId Customer user ID
     * @return Count of wishlisted items
     */
    int getWishlistCount(Long userId);

    /**
     * Retrieves the customer's Wishlist with loaded items.
     * Does not mutate the database if no wishlist exists.
     *
     * @param userId Customer user ID
     * @return Wishlist with items
     */
    Wishlist getCustomerWishlist(Long userId);

    /**
     * Toggles a product in the customer's wishlist.
     * If already present, removes it; if absent, adds it.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return WishlistOperationResult
     */
    WishlistOperationResult toggleProduct(Long userId, Long productId);

    /**
     * Alias for addProduct.
     */
    default WishlistOperationResult addProductToWishlist(Long userId, Long productId) {
        return addProduct(userId, productId);
    }

    /**
     * Alias for removeProduct.
     */
    default WishlistOperationResult removeProductFromWishlist(Long userId, Long productId) {
        return removeProduct(userId, productId);
    }

    /**
     * Alias for toggleProduct.
     */
    default WishlistOperationResult toggleProductInWishlist(Long userId, Long productId) {
        return toggleProduct(userId, productId);
    }
}
