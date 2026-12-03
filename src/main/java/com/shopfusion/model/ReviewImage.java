package com.shopfusion.model;

import java.sql.Timestamp;

/**
 * Domain entity representing an image attached to a product review.
 * Maps to the `review_images` database table.
 */
public class ReviewImage {

    private Long id;
    private Long reviewId;
    private String imageUrl;
    private Integer displayOrder = 0;
    private Timestamp createdAt;

    public ReviewImage() {
    }

    public ReviewImage(Long reviewId, String imageUrl, Integer displayOrder) {
        this.reviewId = reviewId;
        this.imageUrl = imageUrl;
        this.displayOrder = (displayOrder != null) ? displayOrder : 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = (displayOrder != null) ? displayOrder : 0;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
