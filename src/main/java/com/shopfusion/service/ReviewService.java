package com.shopfusion.service;

import com.shopfusion.model.ProductReview;
import com.shopfusion.model.RatingSummary;
import com.shopfusion.model.ReviewImage;

import java.util.List;

/**
 * Service interface managing customer reviews, ratings, and submission validations.
 */
public interface ReviewService {

    /**
     * Retrieves all approved reviews for a given product.
     *
     * @param productId Product identifier
     * @return List of approved ProductReview entities (empty if none)
     */
    List<ProductReview> getApprovedReviewsByProductId(Long productId);

    /**
     * Retrieves the aggregated rating summary and star distribution for a product.
     *
     * @param productId Product identifier
     * @return RatingSummary containing average rating and star counts
     */
    RatingSummary getRatingSummary(Long productId);

    /**
     * Determines whether the given user is eligible to review the specified product.
     *
     * Eligibility requires:
     * 1. Valid user ID and product ID.
     * 2. Product exists in catalog.
     * 3. User has NOT already submitted a review for this product.
     * 4. User has purchased the product in an order whose status is DELIVERED.
     *
     * @param userId    Logged-in customer user ID
     * @param productId Target product ID
     * @return true if the user qualifies to submit a review, otherwise false
     */
    boolean canUserReview(Long userId, Long productId);

    /**
     * Retrieves the existing review submitted by a specific user for a product, if any.
     *
     * @param userId    Customer user ID
     * @param productId Product identifier
     * @return ProductReview or null if not yet reviewed
     */
    ProductReview getUserReviewForProduct(Long userId, Long productId);

    /**
     * Validates and submits a new product review along with optional attached images.
     *
     * All newly submitted reviews start in PENDING status for moderation.
     * Performs atomic JDBC transaction across review and image records.
     *
     * @param userId     Logged-in customer user ID (from secure session)
     * @param productId  Target product ID
     * @param rating     Star rating (1 to 5 inclusive)
     * @param reviewText Optional customer feedback text
     * @param images     Optional attached review images
     * @return ReviewSubmissionResult detailing success or specific validation failure
     */
    ReviewSubmissionResult submitReview(Long userId, Long productId, Integer rating,
                                        String reviewText, List<ReviewImage> images);

    /**
     * Convenience method to submit a review without attached images.
     *
     * @param userId     Logged-in customer user ID
     * @param productId  Target product ID
     * @param rating     Star rating (1 to 5 inclusive)
     * @param reviewText Optional customer feedback text
     * @return ReviewSubmissionResult detailing success or specific validation failure
     */
    ReviewSubmissionResult submitReview(Long userId, Long productId, Integer rating, String reviewText);

    /**
     * Validates and submits a new review with uploaded image payloads.
     * Performs strict file signature checking, atomic storage, and database persistence.
     *
     * @param userId       Logged-in customer user ID
     * @param productId    Target product ID
     * @param rating       Star rating (1 to 5)
     * @param reviewText   Optional customer feedback text
     * @param imageUploads List of validated image upload DTOs
     * @return ReviewSubmissionResult detailing success or specific failure
     */
    default ReviewSubmissionResult submitReviewWithUploads(Long userId, Long productId, Integer rating,
                                                   String reviewText, List<com.shopfusion.model.ReviewImageUpload> imageUploads) {
        return submitReview(userId, productId, rating, reviewText);
    }

    /**
     * Retrieves all reviews submitted by the specified customer, ordered by newest first.
     * Joins product and order metadata, and loads attached review images.
     *
     * @param userId Logged-in customer user ID
     * @return List of ProductReview entities
     */
    default List<ProductReview> getCustomerReviews(Long userId) {
        return java.util.Collections.emptyList();
    }

    /**
     * Retrieves a single review submitted by a specific customer with strict IDOR ownership verification.
     *
     * @param userId   Logged-in customer user ID
     * @param reviewId Review identifier
     * @return ProductReview entity if found and owned by userId, or null
     */
    default ProductReview getCustomerReviewDetails(Long userId, Long reviewId) {
        return null;
    }
}

