package com.shopfusion.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Domain entity representing a customer's product view history record.
 * Maps to the `recently_viewed_products` database table.
 */
public class RecentlyViewedProduct {

    // Database fields
    private Long id;
    private Long userId;
    private Long productId;
    private Timestamp viewedAt;

    // Joined catalog display fields (for UI consumption)
    private String productName;
    private String productSlug;
    private BigDecimal productPrice;
    private BigDecimal productDiscountPrice;
    private String productImage;
    private boolean inStock = true;
    private String brandName;
    private String categoryName;
    private BigDecimal averageRating = BigDecimal.ZERO;
    private int reviewCount = 0;

    public RecentlyViewedProduct() {
    }

    public RecentlyViewedProduct(Long id, Long userId, Long productId, Timestamp viewedAt) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.viewedAt = viewedAt;
    }

    public RecentlyViewedProduct(Long userId, Long productId) {
        this.userId = userId;
        this.productId = productId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Timestamp getViewedAt() {
        return viewedAt;
    }

    public void setViewedAt(Timestamp viewedAt) {
        this.viewedAt = viewedAt;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getProductSlug() {
        return productSlug;
    }

    public void setProductSlug(String productSlug) {
        this.productSlug = productSlug;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(BigDecimal productPrice) {
        this.productPrice = productPrice;
    }

    public BigDecimal getProductDiscountPrice() {
        return productDiscountPrice;
    }

    public void setProductDiscountPrice(BigDecimal productDiscountPrice) {
        this.productDiscountPrice = productDiscountPrice;
    }

    public String getProductImage() {
        return productImage;
    }

    public void setProductImage(String productImage) {
        this.productImage = productImage;
    }

    public boolean isInStock() {
        return inStock;
    }

    public void setInStock(boolean inStock) {
        this.inStock = inStock;
    }

    public boolean isHasDiscount() {
        return productDiscountPrice != null && productPrice != null && productDiscountPrice.compareTo(productPrice) < 0;
    }

    public boolean getHasDiscount() {
        return isHasDiscount();
    }

    public int getDiscountPercentage() {
        if (!isHasDiscount() || productPrice == null || productPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        BigDecimal diff = productPrice.subtract(productDiscountPrice);
        BigDecimal pct = diff.divide(productPrice, 2, java.math.RoundingMode.HALF_UP).multiply(new BigDecimal(100));
        return pct.intValue();
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public BigDecimal getAverageRating() {
        return averageRating != null ? averageRating : BigDecimal.ZERO;
    }

    public void setAverageRating(BigDecimal averageRating) {
        this.averageRating = averageRating;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    @Override
    public String toString() {
        return "RecentlyViewedProduct{" +
                "id=" + id +
                ", userId=" + userId +
                ", productId=" + productId +
                ", viewedAt=" + viewedAt +
                ", productName='" + productName + '\'' +
                ", inStock=" + inStock +
                '}';
    }
}
