package com.shopfusion.service.impl;

import com.shopfusion.dao.ProductDAO;
import com.shopfusion.dao.RecentlyViewedDAO;
import com.shopfusion.dao.impl.ProductDAOImpl;
import com.shopfusion.dao.impl.RecentlyViewedDAOImpl;
import com.shopfusion.model.Product;
import com.shopfusion.model.RecentlyViewedProduct;
import com.shopfusion.service.RecentlyViewedService;

import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service implementation for Recently Viewed Products.
 *
 * Enforces:
 * - Positive parameter validation for user ID and product ID
 * - Catalog product existence verification before recording history
 * - Safe limits on retrieval to prevent resource exhaustion
 * - Server-side customer ownership scoping
 */
public class RecentlyViewedServiceImpl implements RecentlyViewedService {

    private static final Logger LOGGER = Logger.getLogger(RecentlyViewedServiceImpl.class.getName());

    public static final int DEFAULT_LIMIT = 10;
    public static final int MAX_LIMIT = 50;

    private final RecentlyViewedDAO recentlyViewedDAO;
    private final ProductDAO productDAO;

    public RecentlyViewedServiceImpl() {
        this(new RecentlyViewedDAOImpl(), new ProductDAOImpl());
    }

    public RecentlyViewedServiceImpl(RecentlyViewedDAO recentlyViewedDAO, ProductDAO productDAO) {
        this.recentlyViewedDAO = recentlyViewedDAO;
        this.productDAO = productDAO;
    }

    @Override
    public boolean recordProductView(Long userId, Long productId) {
        // 1. Validate User ID
        if (userId == null || userId <= 0) {
            return false;
        }

        // 2. Validate Product ID
        if (productId == null || productId <= 0) {
            return false;
        }

        // 3. Verify Product Existence in Catalog
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            LOGGER.log(Level.WARNING, "Attempted to record view for non-existent product ID: {0}", productId);
            return false;
        }

        // 4. Delegate atomic upsert to DAO
        try {
            return recentlyViewedDAO.recordProductView(userId, productId);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error recording product view for user " + userId + " and product " + productId, e);
            return false;
        }
    }

    @Override
    public List<RecentlyViewedProduct> getRecentlyViewed(Long userId, int limit) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }

        // Enforce safe bounds
        int boundedLimit = limit <= 0 ? DEFAULT_LIMIT : Math.min(limit, MAX_LIMIT);

        try {
            return recentlyViewedDAO.findRecentlyViewedByUserId(userId, boundedLimit);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error retrieving recently viewed products for user " + userId, e);
            return Collections.emptyList();
        }
    }

    @Override
    public boolean removeProductView(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        try {
            return recentlyViewedDAO.removeProductView(userId, productId);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error removing product view for user " + userId + " and product " + productId, e);
            return false;
        }
    }

    @Override
    public boolean clearRecentlyViewed(Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }

        try {
            return recentlyViewedDAO.clearRecentlyViewed(userId);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error clearing recently viewed products for user " + userId, e);
            return false;
        }
    }

    @Override
    public int countRecentlyViewed(Long userId) {
        if (userId == null || userId <= 0) {
            return 0;
        }

        try {
            return recentlyViewedDAO.countRecentlyViewed(userId);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error counting recently viewed products for user " + userId, e);
            return 0;
        }
    }
}
