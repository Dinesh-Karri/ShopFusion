package com.shopfusion.service;

import com.shopfusion.model.ProductReview;

import java.util.List;

/**
 * Service interface for administrative product review moderation and lifecycle auditing.
 */
public interface ReviewModerationService {

    /**
     * Retrieves all product reviews currently awaiting moderation (status = PENDING),
     * ordered newest first, with reviewer and attached image metadata.
     *
     * @return List of pending ProductReview entities
     */
    List<ProductReview> getPendingReviews();

    /**
     * Returns the count of reviews currently in PENDING moderation status.
     *
     * @return Total pending reviews count
     */
    int countPendingReviews();

    /**
     * Retrieves a single review by its ID with full details for administrative inspection.
     *
     * @param reviewId Review ID
     * @return ProductReview entity or null if not found
     */
    ProductReview getReviewByIdForAdmin(Long reviewId);

    /**
     * Approves a customer review (transitions status from PENDING to APPROVED).
     * Enforces one-way status transitions and logs the event in admin_activity_logs.
     *
     * @param adminUserId Administrator user ID performing the action
     * @param reviewId    Target review ID
     * @param ipAddress   Client IP address
     * @return ModerationResult indicating outcome and status
     */
    ModerationResult approveReview(Long adminUserId, Long reviewId, String ipAddress);

    /**
     * Rejects a customer review (transitions status from PENDING to REJECTED).
     * Enforces one-way status transitions and logs the event in admin_activity_logs.
     *
     * @param adminUserId Administrator user ID performing the action
     * @param reviewId    Target review ID
     * @param ipAddress   Client IP address
     * @return ModerationResult indicating outcome and status
     */
    ModerationResult rejectReview(Long adminUserId, Long reviewId, String ipAddress);
}
