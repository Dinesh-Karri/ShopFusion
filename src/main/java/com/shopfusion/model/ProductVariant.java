package com.shopfusion.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class ProductVariant {

    private Long id;
    private Long productId;
    private String sku;
    private String size;
    private String color;
    private String colorCode;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private BigDecimal weight;
    private String status;

    // Inventory fields
    private Integer availableQuantity;
    private Integer reservedQuantity;
    private Integer reorderLevel;

    public ProductVariant() {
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

    public String getColorCode() {
        return colorCode;
    }

    public void setColorCode(String colorCode) {
        this.colorCode = colorCode;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getDiscountPrice() {
        return discountPrice;
    }

    public void setDiscountPrice(BigDecimal discountPrice) {
        this.discountPrice = discountPrice;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(Integer availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public Integer getReservedQuantity() {
        return reservedQuantity;
    }

    public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    // Presentation helpers

    public boolean isHasDiscount() {
        return discountPrice != null && price != null
                && discountPrice.compareTo(price) < 0
                && price.compareTo(BigDecimal.ZERO) > 0;
    }

    public Integer getDiscountPercentage() {
        if (isHasDiscount()) {
            BigDecimal diff = price.subtract(discountPrice);
            BigDecimal percentage = diff.divide(price, 4, java.math.RoundingMode.HALF_UP)
                                        .multiply(new BigDecimal(100));
            return percentage.setScale(0, java.math.RoundingMode.HALF_UP).intValue();
        }
        return null;
    }

    public String getFormattedPrice() {
        if (price == null) {
            return "";
        }
        return NumberFormat.getIntegerInstance(new Locale("en", "IN")).format(price);
    }

    public String getFormattedDiscountPrice() {
        if (discountPrice == null) {
            return "";
        }
        return NumberFormat.getIntegerInstance(new Locale("en", "IN")).format(discountPrice);
    }

    public boolean isInStock() {
        return availableQuantity != null && availableQuantity > 0;
    }

    public boolean isLowStock() {
        int threshold = (reorderLevel != null && reorderLevel > 0) ? reorderLevel : 5;
        return availableQuantity != null && availableQuantity > 0 && availableQuantity <= threshold;
    }

    public String getStockStatus() {
        if (availableQuantity == null || availableQuantity <= 0) {
            return "Out of Stock";
        }
        if (isLowStock()) {
            return "Only " + availableQuantity + " left in stock";
        }
        return "In Stock";
    }
}
