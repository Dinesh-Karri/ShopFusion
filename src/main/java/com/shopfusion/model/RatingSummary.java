package com.shopfusion.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

/**
 * DTO representing aggregated rating summary and star distribution for a product.
 * Computed strictly from APPROVED reviews.
 */
public class RatingSummary {

    private Long productId;
    private BigDecimal averageRating = BigDecimal.ZERO;
    private int totalReviews = 0;
    private int fiveStarCount = 0;
    private int fourStarCount = 0;
    private int threeStarCount = 0;
    private int twoStarCount = 0;
    private int oneStarCount = 0;

    public RatingSummary() {
    }

    public RatingSummary(Long productId) {
        this.productId = productId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public BigDecimal getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(BigDecimal averageRating) {
        this.averageRating = (averageRating != null) ? averageRating : BigDecimal.ZERO;
    }

    public int getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(int totalReviews) {
        this.totalReviews = totalReviews;
    }

    public int getFiveStarCount() {
        return fiveStarCount;
    }

    public void setFiveStarCount(int fiveStarCount) {
        this.fiveStarCount = fiveStarCount;
    }

    public int getFourStarCount() {
        return fourStarCount;
    }

    public void setFourStarCount(int fourStarCount) {
        this.fourStarCount = fourStarCount;
    }

    public int getThreeStarCount() {
        return threeStarCount;
    }

    public void setThreeStarCount(int threeStarCount) {
        this.threeStarCount = threeStarCount;
    }

    public int getTwoStarCount() {
        return twoStarCount;
    }

    public void setTwoStarCount(int twoStarCount) {
        this.twoStarCount = twoStarCount;
    }

    public int getOneStarCount() {
        return oneStarCount;
    }

    public void setOneStarCount(int oneStarCount) {
        this.oneStarCount = oneStarCount;
    }

    // Helper methods for presentation

    public String getFormattedAverageRating() {
        if (averageRating == null || totalReviews == 0) {
            return "0.0";
        }
        return String.format(Locale.US, "%.1f", averageRating);
    }

    public int getRatingStars() {
        if (averageRating == null || totalReviews == 0) {
            return 0;
        }
        return (int) Math.round(averageRating.doubleValue());
    }

    public int getPercentage(int count) {
        if (totalReviews <= 0 || count <= 0) {
            return 0;
        }
        return (int) Math.round(((double) count / totalReviews) * 100.0);
    }

    public int getFiveStarPercentage() {
        return getPercentage(fiveStarCount);
    }

    public int getFourStarPercentage() {
        return getPercentage(fourStarCount);
    }

    public int getThreeStarPercentage() {
        return getPercentage(threeStarCount);
    }

    public int getTwoStarPercentage() {
        return getPercentage(twoStarCount);
    }

    public int getOneStarPercentage() {
        return getPercentage(oneStarCount);
    }
}
