package com.shopfusion.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;

public class CartItem {

    private Long id;
    private Long cartId;
    private Long variantId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private LocalDateTime addedAt;
    private LocalDateTime updatedAt;

    // Joined fields for rich display
    private Long productId;
    private String productName;
    private String brandName;
    private String imageUrl;
    private String sku;
    private String size;
    private String color;
    private Integer availableQuantity;

    public CartItem() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public Integer getQuantity() {
        return quantity != null ? quantity : 0;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice != null ? unitPrice : BigDecimal.ZERO;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getBrandName() {
        return brandName;
    }

    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity != null ? availableQuantity : 0;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    // Calculation & Presentation helpers

    public BigDecimal getLineTotal() {
        if (unitPrice == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public String getFormattedUnitPrice() {
        if (unitPrice == null) {
            return "0";
        }
        return NumberFormat.getIntegerInstance(new Locale("en", "IN")).format(unitPrice);
    }

    public String getFormattedLineTotal() {
        BigDecimal total = getLineTotal();
        return NumberFormat.getIntegerInstance(new Locale("en", "IN")).format(total);
    }

    public boolean isOutOfStock() {
        return availableQuantity == null || availableQuantity <= 0;
    }

    public boolean isQuantityExceeded() {
        return availableQuantity != null && quantity != null && quantity > availableQuantity;
    }
}
