package com.shopfusion.model;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Cart {

    private Long id;
    private Long userId;
    private String status; // 'ACTIVE', 'ORDERED', 'ABANDONED'
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private List<CartItem> items = new ArrayList<>();

    public Cart() {
    }

    public Cart(Long id, Long userId, String status) {
        this.id = id;
        this.userId = userId;
        this.status = status;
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

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }

    // Calculations & Helpers

    public BigDecimal getSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        if (items != null) {
            for (CartItem item : items) {
                if (item != null && item.getLineTotal() != null) {
                    subtotal = subtotal.add(item.getLineTotal());
                }
            }
        }
        return subtotal;
    }

    public String getFormattedSubtotal() {
        return NumberFormat.getIntegerInstance(new Locale("en", "IN")).format(getSubtotal());
    }

    public int getTotalQuantity() {
        int total = 0;
        if (items != null) {
            for (CartItem item : items) {
                if (item != null && item.getQuantity() != null) {
                    total += item.getQuantity();
                }
            }
        }
        return total;
    }

    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    public boolean isEmpty() {
        return items == null || items.isEmpty();
    }
}
