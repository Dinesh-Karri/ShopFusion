package com.shopfusion.service;

import java.io.Serializable;

/**
 * Result DTO representing the outcome of an administrative review moderation operation.
 */
public class ModerationResult implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ERROR_UNAUTHORIZED = "UNAUTHORIZED";
    public static final String ERROR_INVALID_ADMIN = "INVALID_ADMIN";
    public static final String ERROR_INVALID_REVIEW = "INVALID_REVIEW";
    public static final String ERROR_REVIEW_NOT_FOUND = "REVIEW_NOT_FOUND";
    public static final String ERROR_INVALID_TRANSITION = "INVALID_TRANSITION";
    public static final String ERROR_CONCURRENT_MODIFICATION = "CONCURRENT_MODIFICATION";
    public static final String ERROR_DATABASE_ERROR = "DATABASE_ERROR";

    private final boolean success;
    private final String message;
    private final String errorCode;
    private final Long reviewId;
    private final String newStatus;

    private ModerationResult(boolean success, String message, String errorCode, Long reviewId, String newStatus) {
        this.success = success;
        this.message = message;
        this.errorCode = errorCode;
        this.reviewId = reviewId;
        this.newStatus = newStatus;
    }

    public static ModerationResult success(Long reviewId, String newStatus, String message) {
        return new ModerationResult(true, message, null, reviewId, newStatus);
    }

    public static ModerationResult failure(String errorCode, String message) {
        return new ModerationResult(false, message, errorCode, null, null);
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

    public String getNewStatus() {
        return newStatus;
    }
}
