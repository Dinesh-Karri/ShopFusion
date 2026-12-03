package com.shopfusion.dao;

import com.shopfusion.model.Order;
import com.shopfusion.model.ProductReview;
import com.shopfusion.model.RatingSummary;
import com.shopfusion.model.ReviewImage;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for product reviews, ratings, and review images.
 */
public interface ReviewDAO {

    /**
     * Inserts a new product review in PENDING moderation status.
     * Participates in the provided database connection/transaction.
     *
     * @param conn   Active database connection
     * @param review Review model containing review details
     * @return Generated review ID, or null on failure
     * @throws SQLException on database error
     */
    Long createReview(Connection conn, ProductReview review) throws SQLException;

    /**
     * Convenience method to insert a review using a new auto-committed connection.
     *
     * @param review Review model
     * @return Generated review ID, or null on failure
     */
    Long createReview(ProductReview review);

    /**
     * Retrieves all APPROVED reviews for a product in descending chronological order.
     * Joins user details for display and loads associated review images.
     *
     * @param productId Product identifier
     * @return List of approved reviews (empty list if none found)
     */
    List<ProductReview> findApprovedReviewsByProductId(Long productId);

    /**
     * Retrieves an existing review submitted by a specific user for a specific product,
     * regardless of moderation status.
     *
     * @param userId    User identifier
     * @param productId Product identifier
     * @return ProductReview if found, or null
     */
    ProductReview findReviewByUserAndProduct(Long userId, Long productId);

    /**
     * Verifies genuine purchase by finding the most recent DELIVERED order
     * where the user purchased any variant of the specified product.
     *
     * Traversal: orders -> order_items.variant_id -> product_variants.id -> product_variants.product_id
     *
     * @param userId    Customer user ID
     * @param productId Target product ID
     * @return Order entity if user purchased and received the product, otherwise null
     */
    Order findDeliveredOrderForUserProduct(Long userId, Long productId);

    /**
     * Checks if the user has purchased any variant of the specified product in any order,
     * regardless of order status.
     *
     * @param userId    Customer user ID
     * @param productId Target product ID
     * @return true if user has an order containing the product
     */
    boolean hasUserPurchasedProduct(Long userId, Long productId);

    /**
     * Inserts a review image record attached to an existing review.
     *
     * @param conn  Active database connection
     * @param image ReviewImage entity
     * @return Generated image ID, or null on failure
     * @throws SQLException on database error
     */
    Long createReviewImage(Connection conn, ReviewImage image) throws SQLException;

    /**
     * Convenience method to insert a review image using a new auto-committed connection.
     *
     * @param image ReviewImage entity
     * @return Generated image ID, or null on failure
     */
    Long createReviewImage(ReviewImage image);

    /**
     * Computes the aggregated rating summary (average and 1-5 star distribution)
     * strictly from APPROVED reviews for the product.
     *
     * @param productId Product identifier
     * @return RatingSummary DTO
     */
    RatingSummary getRatingSummary(Long productId);

    /**
     * Retrieves all images associated with a specific review ID.
     *
     * @param reviewId Review identifier
     * @return List of review images ordered by display_order
     */
    List<ReviewImage> findReviewImagesByReviewId(Long reviewId);

    /**
     * Retrieves a single review by its primary ID.
     *
     * @param reviewId Review identifier
     * @return ProductReview entity or null if not found
     */
    ProductReview findReviewById(Long reviewId);

    /**
     * Retrieves all reviews currently in PENDING moderation status, ordered by newest first.
     * Joins product, user, and order metadata for administrative review.
     *
     * @return List of pending ProductReview entities (with associated images populated)
     */
    default List<ProductReview> findPendingReviews() {
        return java.util.Collections.emptyList();
    }

    /**
     * Counts the total number of reviews currently awaiting moderation (status = PENDING).
     *
     * @return Count of pending reviews
     */
    default int countPendingReviews() {
        return 0;
    }

    /**
     * Atomically transitions a review's moderation status from oldStatus to newStatus.
     * Ensures concurrency safety by checking affected row count.
     *
     * @param reviewId  Target review ID
     * @param oldStatus Expected current status (e.g. PENDING)
     * @param newStatus Desired new status (e.g. APPROVED or REJECTED)
     * @return true if exactly 1 row was updated, false if row was missing or status already changed
     */
    default boolean updateReviewStatus(Long reviewId, String oldStatus, String newStatus) {
        return false;
    }

    /**
     * Retrieves full review details for admin inspection (including product name, user name,
     * order number, and attached images), regardless of moderation status.
     *
     * @param reviewId Target review ID
     * @return Populated ProductReview entity or null
     */
    default ProductReview findReviewDetailsForAdmin(Long reviewId) {
        return null;
    }

    /**
     * Retrieves all reviews submitted by a specific customer, ordered by newest first.
     * Joins product and order metadata, and loads attached review images.
     *
     * @param userId Customer user ID
     * @return List of ProductReview entities
     */
    default List<ProductReview> findReviewsByUserId(Long userId) {
        return java.util.Collections.emptyList();
    }
}

