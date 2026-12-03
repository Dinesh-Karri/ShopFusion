package com.shopfusion.service.impl;

import com.shopfusion.dao.ProductDAO;
import com.shopfusion.dao.ReviewDAO;
import com.shopfusion.dao.impl.ProductDAOImpl;
import com.shopfusion.dao.impl.ReviewDAOImpl;
import com.shopfusion.model.Order;
import com.shopfusion.model.Product;
import com.shopfusion.model.ProductReview;
import com.shopfusion.model.RatingSummary;
import com.shopfusion.model.ReviewImage;
import com.shopfusion.model.ReviewImageUpload;
import com.shopfusion.service.ReviewService;
import com.shopfusion.service.ReviewSubmissionResult;
import com.shopfusion.util.DBConnection;
import com.shopfusion.util.ReviewImageValidator;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of ReviewService handling review eligibility, validation, and submission.
 */
public class ReviewServiceImpl implements ReviewService {

    private static final Logger LOGGER = Logger.getLogger(ReviewServiceImpl.class.getName());
    public static final int MAX_REVIEW_LENGTH = 5000;

    private final ReviewDAO reviewDAO;
    private final ProductDAO productDAO;
    private Path uploadDirectory;

    public ReviewServiceImpl() {
        this(new ReviewDAOImpl(), new ProductDAOImpl());
    }

    public ReviewServiceImpl(ReviewDAO reviewDAO, ProductDAO productDAO) {
        this.reviewDAO = reviewDAO;
        this.productDAO = productDAO;
    }

    public Path getUploadDirectory() {
        return uploadDirectory;
    }

    public void setUploadDirectory(Path uploadDirectory) {
        this.uploadDirectory = uploadDirectory;
    }

    private Path resolveStorageDirectory() {
        if (uploadDirectory != null) {
            return uploadDirectory;
        }
        String sysProp = System.getProperty("shopfusion.upload.dir");
        if (sysProp != null && !sysProp.isBlank()) {
            return Path.of(sysProp);
        }
        // Try webapp uploads/reviews or project root uploads/reviews
        Path webappDir = Path.of("src", "main", "webapp", "uploads", "reviews");
        if (Files.exists(webappDir.getParent())) {
            return webappDir;
        }
        return Path.of(System.getProperty("user.dir"), "uploads", "reviews");
    }

    @Override
    public List<ProductReview> getApprovedReviewsByProductId(Long productId) {
        if (productId == null || productId <= 0) {
            return Collections.emptyList();
        }
        return reviewDAO.findApprovedReviewsByProductId(productId);
    }

    @Override
    public RatingSummary getRatingSummary(Long productId) {
        if (productId == null || productId <= 0) {
            return new RatingSummary(productId);
        }
        return reviewDAO.getRatingSummary(productId);
    }

    @Override
    public boolean canUserReview(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        // 1. Verify product existence
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            return false;
        }

        // 2. Prevent duplicate reviews (regardless of PENDING, APPROVED, or REJECTED status)
        ProductReview existingReview = reviewDAO.findReviewByUserAndProduct(userId, productId);
        if (existingReview != null) {
            return false;
        }

        // 3. Purchase verification: user must have received the product in a DELIVERED order
        Order deliveredOrder = reviewDAO.findDeliveredOrderForUserProduct(userId, productId);
        return deliveredOrder != null;
    }

    @Override
    public ProductReview getUserReviewForProduct(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return null;
        }
        ProductReview review = reviewDAO.findReviewByUserAndProduct(userId, productId);
        if (review != null && review.getId() != null) {
            review.setReviewImages(reviewDAO.findReviewImagesByReviewId(review.getId()));
        }
        return review;
    }


    @Override
    public ReviewSubmissionResult submitReview(Long userId, Long productId, Integer rating,
                                                String reviewText, List<ReviewImage> images) {
        // 1. Validate user ID
        if (userId == null || userId <= 0) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_USER,
                    "Authentication required. Please sign in to submit a review."
            );
        }

        // 2. Validate product ID
        if (productId == null || productId <= 0) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_PRODUCT,
                    "Invalid product identifier."
            );
        }

        // 3. Verify product existence
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_PRODUCT_NOT_FOUND,
                    "Product not found or is no longer available."
            );
        }

        // 4. Duplicate review prevention
        ProductReview existingReview = reviewDAO.findReviewByUserAndProduct(userId, productId);
        if (existingReview != null) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_ALREADY_REVIEWED,
                    "You have already submitted a review for this product."
            );
        }

        // 5. Purchase & fulfillment verification
        Order deliveredOrder = reviewDAO.findDeliveredOrderForUserProduct(userId, productId);
        if (deliveredOrder == null) {
            boolean hasPurchased = reviewDAO.hasUserPurchasedProduct(userId, productId);
            if (hasPurchased) {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_ORDER_NOT_DELIVERED,
                        "You can only review products after your order has been delivered."
                );
            } else {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_NOT_PURCHASED,
                        "You can only review products you have purchased."
                );
            }
        }

        // 6. Validate rating (1 - 5 stars)
        if (rating == null || rating < 1 || rating > 5) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_RATING,
                    "Rating must be between 1 and 5 stars."
            );
        }

        // 7. Validate review text (optional; if provided, trim and check blank / max length)
        String sanitizedText = null;
        if (reviewText != null) {
            String trimmed = reviewText.trim();
            if (trimmed.isEmpty()) {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_INVALID_REVIEW_TEXT,
                        "Review text cannot be blank or contain only whitespace."
                );
            }
            if (trimmed.length() > MAX_REVIEW_LENGTH) {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_INVALID_REVIEW_TEXT,
                        "Review text exceeds maximum allowed length of " + MAX_REVIEW_LENGTH + " characters."
                );
            }
            sanitizedText = trimmed;
        }

        // 8. Assemble ProductReview entity
        ProductReview review = new ProductReview();
        review.setProductId(productId);
        review.setUserId(userId);
        review.setOrderId(deliveredOrder.getId()); // Server-derived verified order ID
        review.setRating(rating);
        review.setReviewText(sanitizedText);
        review.setStatus(ProductReview.STATUS_PENDING);

        // 9. Execute atomic JDBC transaction
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Long reviewId = reviewDAO.createReview(conn, review);
                if (reviewId == null) {
                    conn.rollback();
                    return ReviewSubmissionResult.failure(
                            ReviewSubmissionResult.ERROR_DATABASE_ERROR,
                            "Failed to record review. Please try again."
                    );
                }

                if (images != null && !images.isEmpty()) {
                    int order = 1;
                    for (ReviewImage img : images) {
                        if (img != null && img.getImageUrl() != null && !img.getImageUrl().trim().isEmpty()) {
                            img.setReviewId(reviewId);
                            img.setDisplayOrder(order++);
                            reviewDAO.createReviewImage(conn, img);
                        }
                    }
                }

                conn.commit();
                LOGGER.info("Review ID: " + reviewId + " created in PENDING status for product: " + productId + " by user: " + userId);
                return ReviewSubmissionResult.success(
                        reviewId,
                        productId,
                        "Thank you! Your review has been submitted and is pending moderation."
                );
            } catch (SQLException e) {
                conn.rollback();
                LOGGER.log(Level.SEVERE, "Database error during review submission for product " + productId, e);
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_DATABASE_ERROR,
                        "A database error occurred while submitting your review."
                );
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to obtain DB connection for review submission", e);
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_DATABASE_ERROR,
                    "Unable to establish database connection."
            );
        }
    }

    @Override
    public ReviewSubmissionResult submitReview(Long userId, Long productId, Integer rating, String reviewText) {
        return submitReviewWithUploads(userId, productId, rating, reviewText, Collections.emptyList());
    }

    @Override
    public ReviewSubmissionResult submitReviewWithUploads(Long userId, Long productId, Integer rating,
                                                           String reviewText, List<ReviewImageUpload> imageUploads) {
        // 1. Validate user ID
        if (userId == null || userId <= 0) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_USER,
                    "Authentication required. Please sign in to submit a review."
            );
        }

        // 2. Validate product ID
        if (productId == null || productId <= 0) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_PRODUCT,
                    "Invalid product identifier."
            );
        }

        // 3. Verify product existence
        Product product = productDAO.getProductById(productId);
        if (product == null) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_PRODUCT_NOT_FOUND,
                    "Product not found or is no longer available."
            );
        }

        // 4. Duplicate review prevention
        ProductReview existingReview = reviewDAO.findReviewByUserAndProduct(userId, productId);
        if (existingReview != null) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_ALREADY_REVIEWED,
                    "You have already submitted a review for this product."
            );
        }

        // 5. Purchase & fulfillment verification
        Order deliveredOrder = reviewDAO.findDeliveredOrderForUserProduct(userId, productId);
        if (deliveredOrder == null) {
            boolean hasPurchased = reviewDAO.hasUserPurchasedProduct(userId, productId);
            if (hasPurchased) {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_ORDER_NOT_DELIVERED,
                        "You can only review products after your order has been delivered."
                );
            } else {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_NOT_PURCHASED,
                        "You can only review products you have purchased."
                );
            }
        }

        // 6. Validate rating (1 - 5 stars)
        if (rating == null || rating < 1 || rating > 5) {
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_INVALID_RATING,
                    "Rating must be between 1 and 5 stars."
            );
        }

        // 7. Validate review text
        String sanitizedText = null;
        if (reviewText != null) {
            String trimmed = reviewText.trim();
            if (trimmed.isEmpty()) {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_INVALID_REVIEW_TEXT,
                        "Review text cannot be blank or contain only whitespace."
                );
            }
            if (trimmed.length() > MAX_REVIEW_LENGTH) {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_INVALID_REVIEW_TEXT,
                        "Review text exceeds maximum allowed length of " + MAX_REVIEW_LENGTH + " characters."
                );
            }
            sanitizedText = trimmed;
        }

        // 8. Validate uploaded images FIRST (before DB connection or disk writes)
        List<ReviewImageUpload> validatedUploads = new ArrayList<>();
        if (imageUploads != null && !imageUploads.isEmpty()) {
            if (imageUploads.size() > ReviewImageValidator.MAX_IMAGES_PER_REVIEW) {
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_TOO_MANY_IMAGES,
                        "Maximum " + ReviewImageValidator.MAX_IMAGES_PER_REVIEW + " images allowed per review."
                );
            }

            for (ReviewImageUpload upload : imageUploads) {
                ReviewImageValidator.ValidationResult vr = ReviewImageValidator.validate(upload);
                if (!vr.isValid()) {
                    return ReviewSubmissionResult.failure(vr.getErrorCode(), vr.getErrorMessage());
                }
                validatedUploads.add(vr.getUpload());
            }
        }

        // 9. Assemble ProductReview entity
        ProductReview review = new ProductReview();
        review.setProductId(productId);
        review.setUserId(userId);
        review.setOrderId(deliveredOrder.getId());
        review.setRating(rating);
        review.setReviewText(sanitizedText);
        review.setStatus(ProductReview.STATUS_PENDING);

        // 10. Execute atomic transaction
        List<Path> createdFiles = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Long reviewId = reviewDAO.createReview(conn, review);
                if (reviewId == null) {
                    conn.rollback();
                    return ReviewSubmissionResult.failure(
                            ReviewSubmissionResult.ERROR_DATABASE_ERROR,
                            "Failed to record review. Please try again."
                    );
                }

                if (!validatedUploads.isEmpty()) {
                    Path storageDir = resolveStorageDirectory();
                    if (!Files.exists(storageDir)) {
                        Files.createDirectories(storageDir);
                    }

                    int order = 1;
                    for (ReviewImageUpload upload : validatedUploads) {
                        String safeFileName = ReviewImageValidator.generateSafeFileName(reviewId, upload.getExtension());
                        Path targetPath = storageDir.resolve(safeFileName);

                        // Safe file write
                        Files.write(targetPath, upload.getData(), StandardOpenOption.CREATE_NEW);
                        createdFiles.add(targetPath);

                        // Database record
                        String relativeUrl = "/uploads/reviews/" + safeFileName;
                        ReviewImage img = new ReviewImage(reviewId, relativeUrl, order++);
                        Long imgId = reviewDAO.createReviewImage(conn, img);
                        if (imgId == null) {
                            throw new SQLException("Failed to record review image in database for: " + safeFileName);
                        }
                    }
                }

                conn.commit();
                LOGGER.info("Review ID: " + reviewId + " created in PENDING status for product: " + productId + " with " + createdFiles.size() + " images.");
                return ReviewSubmissionResult.success(
                        reviewId,
                        productId,
                        "Thank you! Your review has been submitted and is pending moderation."
                );
            } catch (Exception e) {
                // Rollback database transaction
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    LOGGER.log(Level.SEVERE, "Rollback failed during review submission", rollbackEx);
                }

                // Delete any created files to prevent orphan files
                for (Path f : createdFiles) {
                    try {
                        Files.deleteIfExists(f);
                    } catch (IOException ioEx) {
                        LOGGER.log(Level.WARNING, "Failed to delete orphan file: " + f, ioEx);
                    }
                }

                if (e instanceof IOException) {
                    LOGGER.log(Level.SEVERE, "File storage error during review image upload", e);
                    return ReviewSubmissionResult.failure(
                            ReviewSubmissionResult.ERROR_FILE_STORAGE_ERROR,
                            "Failed to save uploaded image files. Please try again."
                    );
                }

                LOGGER.log(Level.SEVERE, "Database error during review submission with uploads", e);
                return ReviewSubmissionResult.failure(
                        ReviewSubmissionResult.ERROR_DATABASE_ERROR,
                        "A database error occurred while submitting your review."
                );
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to obtain DB connection for review submission", e);
            return ReviewSubmissionResult.failure(
                    ReviewSubmissionResult.ERROR_DATABASE_ERROR,
                    "Unable to establish database connection."
            );
        }
    }

    @Override
    public List<ProductReview> getCustomerReviews(Long userId) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        return reviewDAO.findReviewsByUserId(userId);
    }

    @Override
    public ProductReview getCustomerReviewDetails(Long userId, Long reviewId) {
        if (userId == null || userId <= 0 || reviewId == null || reviewId <= 0) {
            return null;
        }
        ProductReview review = reviewDAO.findReviewById(reviewId);
        if (review == null) {
            return null;
        }
        // Strict IDOR protection: Verify ownership
        if (!userId.equals(review.getUserId())) {
            LOGGER.warning("IDOR attempt detected: User " + userId + " attempted to access review " + reviewId + " owned by user " + review.getUserId());
            return null;
        }
        if (review.getReviewImages() == null || review.getReviewImages().isEmpty()) {
            review.setReviewImages(reviewDAO.findReviewImagesByReviewId(reviewId));
        }
        return review;
    }
}

