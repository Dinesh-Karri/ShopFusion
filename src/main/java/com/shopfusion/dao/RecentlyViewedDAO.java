package com.shopfusion.dao;

import com.shopfusion.model.RecentlyViewedProduct;

import java.util.List;

/**
 * Data Access Object interface for customer Recently Viewed Products.
 * Maps to the `recently_viewed_products` database table.
 */
public interface RecentlyViewedDAO {

    /**
     * Atomically records or updates a product view for an authenticated customer.
     * If user-product pair exists, updates viewed_at timestamp.
     * Respects the UNIQUE(user_id, product_id) database constraint.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return true if recorded or updated, false on database failure
     */
    boolean recordProductView(Long userId, Long productId);

    /**
     * Retrieves the authenticated customer's recently viewed products, ordered newest-first.
     * Returns enriched models with joined product catalog details.
     *
     * @param userId Customer user ID
     * @param limit  Maximum records to return
     * @return List of RecentlyViewedProduct entities
     */
    List<RecentlyViewedProduct> findRecentlyViewedByUserId(Long userId, int limit);

    /**
     * Removes an individual product from the customer's recently viewed history.
     * Enforces ownership scoping via WHERE user_id = ? AND product_id = ?.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return true if removed, false if absent or error
     */
    boolean removeProductView(Long userId, Long productId);

    /**
     * Clears all recently viewed records for the specified customer.
     * Enforces ownership scoping via WHERE user_id = ?.
     *
     * @param userId Customer user ID
     * @return true if executed successfully, false on error
     */
    boolean clearRecentlyViewed(Long userId);

    /**
     * Counts the total number of recently viewed items for the customer.
     *
     * @param userId Customer user ID
     * @return Total count of viewed items
     */
    int countRecentlyViewed(Long userId);

    default boolean recordView(Long userId, Long productId) {
        return recordProductView(userId, productId);
    }

    default List<RecentlyViewedProduct> getRecentlyViewed(Long userId, int limit) {
        return findRecentlyViewedByUserId(userId, limit);
    }

    default boolean removeProductFromRecentlyViewed(Long userId, Long productId) {
        return removeProductView(userId, productId);
    }
}
