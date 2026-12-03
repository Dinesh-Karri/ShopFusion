package com.shopfusion.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Domain entity representing a customer product review.
 * Maps to the `product_reviews` database table.
 */
public class ProductReview {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    // Database fields
    private Long id;
    private Long productId;
    private Long userId;
    private Long orderId;
    private Integer rating;
    private String reviewText;
    private String status = STATUS_PENDING;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Display & support fields
    private String userName;
    private String userEmail;
    private String productName;
    private String productImage;
    private String orderNumber;

    private List<ReviewImage> reviewImages = new ArrayList<>();
    private boolean verifiedPurchase;

    public ProductReview() {
    }

    public ProductReview(Long productId, Long userId, Long orderId, Integer rating, String reviewText) {
        this.productId = productId;
        this.userId = userId;
        this.orderId = orderId;
        this.rating = rating;
        this.reviewText = reviewText;
        this.status = STATUS_PENDING;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public List<ReviewImage> getReviewImages() {
        return reviewImages;
    }

    public void setReviewImages(List<ReviewImage> reviewImages) {
        this.reviewImages = (reviewImages != null) ? reviewImages : new ArrayList<>();
    }

    public boolean isVerifiedPurchase() {
        return verifiedPurchase;
    }

    public void setVerifiedPurchase(boolean verifiedPurchase) {
        this.verifiedPurchase = verifiedPurchase;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public List<ReviewImage> getImages() {
        return reviewImages;
    }

    public void setImages(List<ReviewImage> images) {
        this.reviewImages = (images != null) ? images : new ArrayList<>();
    }

    /**
     * Obfuscate reviewer email for privacy in public displays (e.g. j***@example.com).
     */
    public String getMaskedEmail() {
        if (userEmail == null || !userEmail.contains("@")) {
            return "";
        }
        int atIndex = userEmail.indexOf('@');
        if (atIndex <= 1) {
            return "*" + userEmail.substring(atIndex);
        }
        return userEmail.charAt(0) + "***" + userEmail.substring(atIndex);
    }
}

