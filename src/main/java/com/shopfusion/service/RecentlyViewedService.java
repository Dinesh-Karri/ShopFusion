package com.shopfusion.service;

import com.shopfusion.model.RecentlyViewedProduct;

import java.util.List;

/**
 * Service interface for Customer Recently Viewed Products.
 */
public interface RecentlyViewedService {

    /**
     * Records or updates a product view for an authenticated customer.
     * Validates user ID, product ID, and product catalog existence before delegating to DAO.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return true if recorded, false if invalid or failed
     */
    boolean recordProductView(Long userId, Long productId);

    /**
     * Retrieves the customer's recently viewed products ordered newest-first.
     * Enforces a safe limit bounds (default 10, max 50).
     *
     * @param userId Customer user ID
     * @param limit  Maximum number of products to return
     * @return List of RecentlyViewedProduct entities
     */
    List<RecentlyViewedProduct> getRecentlyViewed(Long userId, int limit);

    /**
     * Removes an individual product from the customer's view history ensuring server-side ownership.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return true if removed, false otherwise
     */
    boolean removeProductView(Long userId, Long productId);

    /**
     * Clears all view history for the specified customer.
     *
     * @param userId Customer user ID
     * @return true if cleared, false otherwise
     */
    boolean clearRecentlyViewed(Long userId);

    /**
     * Retrieves the total count of recently viewed products for the customer.
     *
     * @param userId Customer user ID
     * @return Total count of viewed items
     */
    int countRecentlyViewed(Long userId);

    default boolean removeProduct(Long userId, Long productId) {
        return removeProductView(userId, productId);
    }

    default int getRecentlyViewedCount(Long userId) {
        return countRecentlyViewed(userId);
    }
}
