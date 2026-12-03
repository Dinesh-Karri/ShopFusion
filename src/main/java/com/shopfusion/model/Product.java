package com.shopfusion.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Product {

    private Long id;
    private Long brandId;
    private Long categoryId;

    private String name;
    private String slug;

    private String shortDescription;
    private String description;

    private BigDecimal basePrice;
    private BigDecimal discountPrice;

    private String gender;
    private String material;
    private String careInstructions;
    private String status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Display fields
    private String brandName;
    private String categoryName;
    private String categorySlug;
    private String imageUrl;

    // Review fields
    private BigDecimal averageRating;
    private Integer reviewCount;

    // Detail collections
    private java.util.List<ProductImage> images = new java.util.ArrayList<>();
    private java.util.List<ProductVariant> variants = new java.util.ArrayList<>();

    public Product() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBrandId() {
        return brandId;
    }

    public void setBrandId(Long brandId) {
        this.brandId = brandId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(BigDecimal discountPrice) {
        this.discountPrice = discountPrice;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public String getCareInstructions() {
        return careInstructions;
    }

    public void setCareInstructions(String careInstructions) {
        this.careInstructions = careInstructions;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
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

    public String getCategorySlug() {
        return categorySlug;
    }

    public void setCategorySlug(String categorySlug) {
        this.categorySlug = categorySlug;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BigDecimal getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(BigDecimal averageRating) {
        this.averageRating = averageRating;
    }

    public Integer getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(Integer reviewCount) {
        this.reviewCount = reviewCount;
    }

    // Helper methods for presentation

    public boolean isHasDiscount() {
        return discountPrice != null && basePrice != null
                && discountPrice.compareTo(basePrice) < 0
                && basePrice.compareTo(BigDecimal.ZERO) > 0;
    }

    public Integer getDiscountPercentage() {
        if (isHasDiscount()) {
            BigDecimal diff = basePrice.subtract(discountPrice);
            BigDecimal percentage = diff.divide(basePrice, 4, java.math.RoundingMode.HALF_UP)
                                        .multiply(new BigDecimal(100));
            return percentage.setScale(0, java.math.RoundingMode.HALF_UP).intValue();
        }
        return null;
    }

    public String getFormattedBasePrice() {
        if (basePrice == null) {
            return "";
        }
        return java.text.NumberFormat.getIntegerInstance(new java.util.Locale("en", "IN")).format(basePrice);
    }

    public String getFormattedDiscountPrice() {
        if (discountPrice == null) {
            return "";
        }
        return java.text.NumberFormat.getIntegerInstance(new java.util.Locale("en", "IN")).format(discountPrice);
    }

    public String getFormattedAverageRating() {
        if (averageRating == null) {
            return "0.0";
        }
        return String.format(java.util.Locale.US, "%.1f", averageRating);
    }

    public int getRatingStars() {
        if (averageRating == null) {
            return 0;
        }
        return (int) Math.round(averageRating.doubleValue());
    }

    public java.util.List<ProductImage> getImages() {
        return images;
    }

    public void setImages(java.util.List<ProductImage> images) {
        this.images = images != null ? images : new java.util.ArrayList<>();
    }

    public java.util.List<ProductVariant> getVariants() {
        return variants;
    }

    public void setVariants(java.util.List<ProductVariant> variants) {
        this.variants = variants != null ? variants : new java.util.ArrayList<>();
    }

    public ProductVariant getDefaultVariant() {
        if (variants != null && !variants.isEmpty()) {
            return variants.get(0);
        }
        return null;
    }

    private Integer totalStock;

    public Integer getTotalStockValue() {
        return totalStock;
    }

    public void setTotalStock(Integer totalStock) {
        this.totalStock = totalStock;
    }

    public int getTotalStock() {
        if (this.totalStock != null) {
            return this.totalStock;
        }
        if (variants != null && !variants.isEmpty()) {
            int total = 0;
            for (ProductVariant v : variants) {
                if (v.getAvailableQuantity() != null && v.getAvailableQuantity() > 0) {
                    total += v.getAvailableQuantity();
                }
            }
            return total;
        }
        return "ACTIVE".equalsIgnoreCase(this.status) ? 50 : 0;
    }

    public boolean isInStock() {
        return getTotalStock() > 0;
    }

    public String getStockStatus() {
        int total = getTotalStock();
        if (total <= 0) {
            return "Out of Stock";
        }
        if (total <= 5) {
            return "Only " + total + " left in stock";
        }
        return "In Stock";
    }
}
