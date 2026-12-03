package com.shopfusion.service;

/**
 * Result DTO representing the outcome of a Wishlist mutation (add, remove, toggle).
 */
public class WishlistOperationResult {

    public static final String SUCCESS_ADDED = "SUCCESS_ADDED";
    public static final String SUCCESS_REMOVED = "SUCCESS_REMOVED";
    public static final String ALREADY_IN_WISHLIST = "ALREADY_IN_WISHLIST";
    public static final String NOT_IN_WISHLIST = "NOT_IN_WISHLIST";
    public static final String INVALID_PRODUCT = "INVALID_PRODUCT";
    public static final String INVALID_USER = "INVALID_USER";
    public static final String UNAUTHORIZED = "UNAUTHORIZED";
    public static final String DATABASE_ERROR = "DATABASE_ERROR";

    private final boolean success;
    private final String status;
    private final String message;
    private final Long productId;
    private final boolean inWishlist;
    private final int wishlistCount;

    public WishlistOperationResult(boolean success, String status, String message,
                                   Long productId, boolean inWishlist, int wishlistCount) {
        this.success = success;
        this.status = status;
        this.message = message;
        this.productId = productId;
        this.inWishlist = inWishlist;
        this.wishlistCount = wishlistCount;
    }

    public static WishlistOperationResult successAdded(Long productId, int count) {
        return new WishlistOperationResult(true, SUCCESS_ADDED, "Product added to your wishlist.", productId, true, count);
    }

    public static WishlistOperationResult successRemoved(Long productId, int count) {
        return new WishlistOperationResult(true, SUCCESS_REMOVED, "Product removed from your wishlist.", productId, false, count);
    }

    public static WishlistOperationResult alreadyInWishlist(Long productId, int count) {
        return new WishlistOperationResult(true, ALREADY_IN_WISHLIST, "Product is already in your wishlist.", productId, true, count);
    }

    public static WishlistOperationResult notInWishlist(Long productId, int count) {
        return new WishlistOperationResult(false, NOT_IN_WISHLIST, "Product is not in your wishlist.", productId, false, count);
    }

    public static WishlistOperationResult failure(String status, String message) {
        return new WishlistOperationResult(false, status, message, null, false, 0);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    public Long getProductId() {
        return productId;
    }

    public boolean isInWishlist() {
        return inWishlist;
    }

    public int getWishlistCount() {
        return wishlistCount;
    }

    @Override
    public String toString() {
        return "WishlistOperationResult{" +
                "success=" + success +
                ", status='" + status + '\'' +
                ", message='" + message + '\'' +
                ", productId=" + productId +
                ", inWishlist=" + inWishlist +
                ", wishlistCount=" + wishlistCount +
                '}';
    }
}
