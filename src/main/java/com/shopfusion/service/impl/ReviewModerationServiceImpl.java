package com.shopfusion.service.impl;

import com.shopfusion.dao.AdminActivityLogDAO;
import com.shopfusion.dao.ReviewDAO;
import com.shopfusion.dao.impl.AdminActivityLogDAOImpl;
import com.shopfusion.dao.impl.ReviewDAOImpl;
import com.shopfusion.model.ProductReview;
import com.shopfusion.service.ModerationResult;
import com.shopfusion.service.ReviewModerationService;

import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of ReviewModerationService enforcing one-way moderation transitions,
 * concurrency conflict detection, and audit logging.
 */
public class ReviewModerationServiceImpl implements ReviewModerationService {

    private static final Logger LOGGER = Logger.getLogger(ReviewModerationServiceImpl.class.getName());

    private final ReviewDAO reviewDAO;
    private final AdminActivityLogDAO activityLogDAO;

    public ReviewModerationServiceImpl() {
        this(new ReviewDAOImpl(), new AdminActivityLogDAOImpl());
    }

    public ReviewModerationServiceImpl(ReviewDAO reviewDAO, AdminActivityLogDAO activityLogDAO) {
        this.reviewDAO = reviewDAO;
        this.activityLogDAO = activityLogDAO;
    }

    @Override
    public List<ProductReview> getPendingReviews() {
        try {
            return reviewDAO.findPendingReviews();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load pending reviews for moderation", e);
            return Collections.emptyList();
        }
    }

    @Override
    public int countPendingReviews() {
        try {
            return reviewDAO.countPendingReviews();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to count pending reviews", e);
            return 0;
        }
    }

    @Override
    public ProductReview getReviewByIdForAdmin(Long reviewId) {
        if (reviewId == null || reviewId <= 0) {
            return null;
        }
        try {
            return reviewDAO.findReviewDetailsForAdmin(reviewId);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch review details for admin: " + reviewId, e);
            return null;
        }
    }

    @Override
    public ModerationResult approveReview(Long adminUserId, Long reviewId, String ipAddress) {
        // 1. Validate inputs
        if (adminUserId == null || adminUserId <= 0) {
            return ModerationResult.failure(ModerationResult.ERROR_INVALID_ADMIN, "Invalid administrator identifier.");
        }
        if (reviewId == null || reviewId <= 0) {
            return ModerationResult.failure(ModerationResult.ERROR_INVALID_REVIEW, "Invalid review identifier.");
        }

        // 2. Verify review exists and is currently PENDING
        ProductReview review = reviewDAO.findReviewById(reviewId);
        if (review == null) {
            return ModerationResult.failure(ModerationResult.ERROR_REVIEW_NOT_FOUND, "Review #" + reviewId + " not found.");
        }

        if (!ProductReview.STATUS_PENDING.equalsIgnoreCase(review.getStatus())) {
            return ModerationResult.failure(
                    ModerationResult.ERROR_INVALID_TRANSITION,
                    "Only PENDING reviews can be approved. Current status is " + review.getStatus() + "."
            );
        }

        // 3. Perform atomic conditional update
        boolean updated = reviewDAO.updateReviewStatus(reviewId, ProductReview.STATUS_PENDING, ProductReview.STATUS_APPROVED);
        if (!updated) {
            return ModerationResult.failure(
                    ModerationResult.ERROR_CONCURRENT_MODIFICATION,
                    "Review could not be approved. It may have already been moderated by another administrator."
            );
        }

        // 4. Log admin audit activity
        try {
            activityLogDAO.logActivity(
                    adminUserId,
                    "REVIEW_APPROVED",
                    "PRODUCT_REVIEW",
                    reviewId,
                    "Approved review #" + reviewId + " for product #" + review.getProductId(),
                    ipAddress
            );
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to record admin activity log for review approval: " + reviewId, e);
        }

        LOGGER.info("Admin " + adminUserId + " approved review " + reviewId + " for product " + review.getProductId());
        return ModerationResult.success(
                reviewId,
                ProductReview.STATUS_APPROVED,
                "Review #" + reviewId + " has been approved successfully."
        );
    }

    @Override
    public ModerationResult rejectReview(Long adminUserId, Long reviewId, String ipAddress) {
        // 1. Validate inputs
        if (adminUserId == null || adminUserId <= 0) {
            return ModerationResult.failure(ModerationResult.ERROR_INVALID_ADMIN, "Invalid administrator identifier.");
        }
        if (reviewId == null || reviewId <= 0) {
            return ModerationResult.failure(ModerationResult.ERROR_INVALID_REVIEW, "Invalid review identifier.");
        }

        // 2. Verify review exists and is currently PENDING
        ProductReview review = reviewDAO.findReviewById(reviewId);
        if (review == null) {
            return ModerationResult.failure(ModerationResult.ERROR_REVIEW_NOT_FOUND, "Review #" + reviewId + " not found.");
        }

        if (!ProductReview.STATUS_PENDING.equalsIgnoreCase(review.getStatus())) {
            return ModerationResult.failure(
                    ModerationResult.ERROR_INVALID_TRANSITION,
                    "Only PENDING reviews can be rejected. Current status is " + review.getStatus() + "."
            );
        }

        // 3. Perform atomic conditional update
        boolean updated = reviewDAO.updateReviewStatus(reviewId, ProductReview.STATUS_PENDING, ProductReview.STATUS_REJECTED);
        if (!updated) {
            return ModerationResult.failure(
                    ModerationResult.ERROR_CONCURRENT_MODIFICATION,
                    "Review could not be rejected. It may have already been moderated by another administrator."
            );
        }

        // 4. Log admin audit activity
        try {
            activityLogDAO.logActivity(
                    adminUserId,
                    "REVIEW_REJECTED",
                    "PRODUCT_REVIEW",
                    reviewId,
                    "Rejected review #" + reviewId + " for product #" + review.getProductId(),
                    ipAddress
            );
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to record admin activity log for review rejection: " + reviewId, e);
        }

        LOGGER.info("Admin " + adminUserId + " rejected review " + reviewId + " for product " + review.getProductId());
        return ModerationResult.success(
                reviewId,
                ProductReview.STATUS_REJECTED,
                "Review #" + reviewId + " has been rejected."
        );
    }
}
