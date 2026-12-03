package com.shopfusion.service;

/**
 * Result DTO returned upon attempting to submit a customer product review.
 */
public class ReviewSubmissionResult {

    public static final String ERROR_INVALID_USER = "INVALID_USER";
    public static final String ERROR_INVALID_PRODUCT = "INVALID_PRODUCT";
    public static final String ERROR_PRODUCT_NOT_FOUND = "PRODUCT_NOT_FOUND";
    public static final String ERROR_NOT_PURCHASED = "NOT_PURCHASED";
    public static final String ERROR_ORDER_NOT_DELIVERED = "ORDER_NOT_DELIVERED";
    public static final String ERROR_ALREADY_REVIEWED = "ALREADY_REVIEWED";
    public static final String ERROR_INVALID_RATING = "INVALID_RATING";
    public static final String ERROR_INVALID_REVIEW_TEXT = "INVALID_REVIEW_TEXT";
    public static final String ERROR_DATABASE_ERROR = "DATABASE_ERROR";
    public static final String ERROR_INVALID_IMAGE = "INVALID_IMAGE";
    public static final String ERROR_TOO_MANY_IMAGES = "TOO_MANY_IMAGES";
    public static final String ERROR_IMAGE_TOO_LARGE = "IMAGE_TOO_LARGE";
    public static final String ERROR_FILE_STORAGE_ERROR = "FILE_STORAGE_ERROR";

    private final boolean success;
    private final String message;
    private final String errorCode;
    private final Long reviewId;
    private final Long productId;
    private final String status;

    private ReviewSubmissionResult(boolean success, String message, String errorCode,
                                   Long reviewId, Long productId, String status) {
        this.success = success;
        this.message = message;
        this.errorCode = errorCode;
        this.reviewId = reviewId;
        this.productId = productId;
        this.status = status;
    }

    public static ReviewSubmissionResult success(Long reviewId, Long productId, String message) {
        return new ReviewSubmissionResult(true, message, null, reviewId, productId, "PENDING");
    }

    public static ReviewSubmissionResult failure(String errorCode, String message) {
        return new ReviewSubmissionResult(false, message, errorCode, null, null, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public Long getProductId() {
        return productId;
    }

    public String getStatus() {
        return status;
    }
}
