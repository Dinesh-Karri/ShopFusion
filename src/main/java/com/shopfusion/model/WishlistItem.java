package com.shopfusion.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Domain entity representing an individual item inside a Wishlist.
 * Maps to the `wishlist_items` table in the database.
 */
public class WishlistItem {

    // Database fields
    private Long id;
    private Long wishlistId;
    private Long productId;
    private Timestamp addedAt;

    // Display fields joined from products/images/variants
    private String productName;
    private String productSlug;
    private BigDecimal productPrice;
    private BigDecimal productDiscountPrice;
    private String productImage;
    private boolean inStock = true;

    public WishlistItem() {
    }

    public WishlistItem(Long id, Long wishlistId, Long productId, Timestamp addedAt) {
        this.id = id;
        this.wishlistId = wishlistId;
        this.productId = productId;
        this.addedAt = addedAt;
    }

    public WishlistItem(Long wishlistId, Long productId) {
        this.wishlistId = wishlistId;
        this.productId = productId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getWishlistId() {
        return wishlistId;
    }

    public void setWishlistId(Long wishlistId) {
        this.wishlistId = wishlistId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Timestamp getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(Timestamp addedAt) {
        this.addedAt = addedAt;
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

    @Override
    public String toString() {
        return "WishlistItem{" +
                "id=" + id +
                ", wishlistId=" + wishlistId +
                ", productId=" + productId +
                ", addedAt=" + addedAt +
                ", productName='" + productName + '\'' +
                ", inStock=" + inStock +
                '}';
    }
}
