package com.shopfusion.dao;

import com.shopfusion.model.Wishlist;
import com.shopfusion.model.WishlistItem;

import java.util.List;

/**
 * Data Access Object for customer Wishlists and Wishlist Items.
 */
public interface WishlistDAO {

    /**
     * Finds the primary wishlist for the specified customer.
     *
     * @param userId Customer user ID
     * @return Wishlist entity or null if none exists
     */
    Wishlist findByUserId(Long userId);

    /**
     * Retrieves the existing primary wishlist for the user, or atomically creates one if none exists.
     * Concurrency-safe against duplicate wishlist creation.
     *
     * @param userId Customer user ID
     * @return Existing or newly created Wishlist entity
     */
    Wishlist getOrCreateWishlist(Long userId);

    /**
     * Retrieves all items in a wishlist, joining product metadata (name, slug, price, primary image, status).
     *
     * @param wishlistId Wishlist identifier
     * @return List of WishlistItem entities ordered by newest first
     */
    List<WishlistItem> findItemsByWishlistId(Long wishlistId);

    /**
     * Checks if a specific product is already present in the specified wishlist.
     *
     * @param wishlistId Wishlist identifier
     * @param productId  Product identifier
     * @return true if the item exists in the wishlist, false otherwise
     */
    boolean containsProduct(Long wishlistId, Long productId);

    /**
     * Adds a product to the specified wishlist.
     * Enforces duplicate protection via unique constraint.
     *
     * @param wishlistId Wishlist identifier
     * @param productId  Product identifier
     * @return true if inserted, false if already present or error
     */
    boolean addProduct(Long wishlistId, Long productId);

    /**
     * Removes a product from a specific wishlist by wishlistId and productId.
     *
     * @param wishlistId Wishlist identifier
     * @param productId  Product identifier
     * @return true if 1 item was deleted, false otherwise
     */
    boolean removeProduct(Long wishlistId, Long productId);

    /**
     * Removes a product from the customer's wishlist ensuring strict server-side ownership.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return true if 1 item was deleted, false otherwise
     */
    boolean removeProductForUser(Long userId, Long productId);

    /**
     * Counts the total number of items in the specified wishlist.
     *
     * @param wishlistId Wishlist identifier
     * @return Total item count
     */
    int countItems(Long wishlistId);
}
