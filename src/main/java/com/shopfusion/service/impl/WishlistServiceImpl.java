package com.shopfusion.service.impl;

import com.shopfusion.dao.ProductDAO;
import com.shopfusion.dao.WishlistDAO;
import com.shopfusion.dao.impl.ProductDAOImpl;
import com.shopfusion.dao.impl.WishlistDAOImpl;
import com.shopfusion.model.Product;
import com.shopfusion.model.Wishlist;
import com.shopfusion.model.WishlistItem;
import com.shopfusion.service.WishlistOperationResult;
import com.shopfusion.service.WishlistService;

import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service implementation for Wishlist operations.
 * Enforces server-side ownership, positive ID validation, product catalog existence,
 * and concurrency-safe duplicate prevention.
 */
public class WishlistServiceImpl implements WishlistService {

    private static final Logger LOGGER = Logger.getLogger(WishlistServiceImpl.class.getName());

    private final WishlistDAO wishlistDAO;
    private final ProductDAO productDAO;

    public WishlistServiceImpl() {
        this(new WishlistDAOImpl(), new ProductDAOImpl());
    }

    public WishlistServiceImpl(WishlistDAO wishlistDAO, ProductDAO productDAO) {
        this.wishlistDAO = wishlistDAO;
        this.productDAO = productDAO;
    }

    @Override
    public Wishlist getOrCreateWishlist(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }
        return wishlistDAO.getOrCreateWishlist(userId);
    }

    @Override
    public List<WishlistItem> getWishlistItems(Long userId) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        Wishlist wishlist = wishlistDAO.findByUserId(userId);
        if (wishlist == null) {
            return Collections.emptyList();
        }
        return wishlistDAO.findItemsByWishlistId(wishlist.getId());
    }

    @Override
    public boolean isProductInWishlist(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return false;
        }
        Wishlist wishlist = wishlistDAO.findByUserId(userId);
        if (wishlist == null) {
            return false;
        }
        return wishlistDAO.containsProduct(wishlist.getId(), productId);
    }

    @Override
    public WishlistOperationResult addProduct(Long userId, Long productId) {
        // 1. Validate User ID
        if (userId == null || userId <= 0) {
            return WishlistOperationResult.failure(
                    WishlistOperationResult.INVALID_USER,
                    "Authentication required. Please sign in to manage your wishlist."
            );
        }

        // 2. Validate Product ID
        if (productId == null || productId <= 0) {
            return WishlistOperationResult.failure(
                    WishlistOperationResult.INVALID_PRODUCT,
                    "Invalid product identifier."
            );
        }

        // 3. Verify Product Existence in Catalog
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            return WishlistOperationResult.failure(
                    WishlistOperationResult.INVALID_PRODUCT,
                    "The selected product does not exist or is no longer available."
            );
        }

        try {
            // 4. Retrieve or Create Primary Wishlist
            Wishlist wishlist = wishlistDAO.getOrCreateWishlist(userId);
            if (wishlist == null) {
                return WishlistOperationResult.failure(
                        WishlistOperationResult.DATABASE_ERROR,
                        "Unable to access your wishlist at this time."
                );
            }

            // 5. Check if already present (idempotent duplicate prevention)
            if (wishlistDAO.containsProduct(wishlist.getId(), productId)) {
                int count = wishlistDAO.countItems(wishlist.getId());
                return WishlistOperationResult.alreadyInWishlist(productId, count);
            }

            // 6. Add Item
            boolean added = wishlistDAO.addProduct(wishlist.getId(), productId);
            int count = wishlistDAO.countItems(wishlist.getId());

            if (added) {
                return WishlistOperationResult.successAdded(productId, count);
            } else {
                // Handled gracefully in race condition where duplicate key was hit concurrently
                return WishlistOperationResult.alreadyInWishlist(productId, count);
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error adding product " + productId + " for user " + userId, e);
            return WishlistOperationResult.failure(
                    WishlistOperationResult.DATABASE_ERROR,
                    "An unexpected error occurred while adding the item to your wishlist."
            );
        }
    }

    @Override
    public WishlistOperationResult removeProduct(Long userId, Long productId) {
        // 1. Validate User ID
        if (userId == null || userId <= 0) {
            return WishlistOperationResult.failure(
                    WishlistOperationResult.INVALID_USER,
                    "Authentication required. Please sign in to manage your wishlist."
            );
        }

        // 2. Validate Product ID
        if (productId == null || productId <= 0) {
            return WishlistOperationResult.failure(
                    WishlistOperationResult.INVALID_PRODUCT,
                    "Invalid product identifier."
            );
        }

        try {
            Wishlist wishlist = wishlistDAO.findByUserId(userId);
            if (wishlist == null) {
                return WishlistOperationResult.notInWishlist(productId, 0);
            }

            // 3. Ownership-safe deletion
            boolean removed = wishlistDAO.removeProductForUser(userId, productId);
            int count = wishlistDAO.countItems(wishlist.getId());

            if (removed) {
                return WishlistOperationResult.successRemoved(productId, count);
            } else {
                return WishlistOperationResult.notInWishlist(productId, count);
            }

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error removing product " + productId + " for user " + userId, e);
            return WishlistOperationResult.failure(
                    WishlistOperationResult.DATABASE_ERROR,
                    "An unexpected error occurred while removing the item from your wishlist."
            );
        }
    }

    @Override
    public int getWishlistCount(Long userId) {
        if (userId == null || userId <= 0) {
            return 0;
        }
        Wishlist wishlist = wishlistDAO.findByUserId(userId);
        if (wishlist == null) {
            return 0;
        }
        return wishlistDAO.countItems(wishlist.getId());
    }

    @Override
    public Wishlist getCustomerWishlist(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }
        Wishlist wishlist = wishlistDAO.findByUserId(userId);
        if (wishlist == null) {
            // Strictly read-only: return detached model with empty items list without writing to DB
            Wishlist emptyWishlist = new Wishlist();
            emptyWishlist.setUserId(userId);
            emptyWishlist.setName("My Wishlist");
            emptyWishlist.setItems(Collections.emptyList());
            return emptyWishlist;
        }
        List<WishlistItem> items = wishlistDAO.findItemsByWishlistId(wishlist.getId());
        wishlist.setItems(items != null ? items : Collections.emptyList());
        return wishlist;
    }

    @Override
    public WishlistOperationResult toggleProduct(Long userId, Long productId) {
        // 1. Validate User ID
        if (userId == null || userId <= 0) {
            return WishlistOperationResult.failure(
                    WishlistOperationResult.INVALID_USER,
                    "Authentication required. Please sign in to manage your wishlist."
            );
        }

        // 2. Validate Product ID
        if (productId == null || productId <= 0) {
            return WishlistOperationResult.failure(
                    WishlistOperationResult.INVALID_PRODUCT,
                    "Invalid product identifier."
            );
        }

        // 3. Verify Product Existence in Catalog
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            return WishlistOperationResult.failure(
                    WishlistOperationResult.INVALID_PRODUCT,
                    "The selected product does not exist or is no longer available."
            );
        }

        try {
            boolean inWishlist = isProductInWishlist(userId, productId);
            if (inWishlist) {
                return removeProduct(userId, productId);
            } else {
                return addProduct(userId, productId);
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error toggling product " + productId + " for user " + userId, e);
            return WishlistOperationResult.failure(
                    WishlistOperationResult.DATABASE_ERROR,
                    "An unexpected error occurred while updating your wishlist."
            );
        }
    }
}
