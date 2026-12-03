package com.shopfusion.model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Domain entity representing a customer's Wishlist.
 * Maps to the `wishlists` table in the database.
 */
public class Wishlist {

    private Long id;
    private Long userId;
    private String name = "My Wishlist";
    private Timestamp createdAt;

    // Optional container for items when populated
    private List<WishlistItem> items = new ArrayList<>();

    public Wishlist() {
    }

    public Wishlist(Long id, Long userId, String name, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.name = (name != null && !name.trim().isEmpty()) ? name : "My Wishlist";
        this.createdAt = createdAt;
    }

    public Wishlist(Long userId, String name) {
        this.userId = userId;
        this.name = (name != null && !name.trim().isEmpty()) ? name : "My Wishlist";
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public List<WishlistItem> getItems() {
        return items;
    }

    public void setItems(List<WishlistItem> items) {
        this.items = (items != null) ? items : new ArrayList<>();
    }

    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    @Override
    public String toString() {
        return "Wishlist{" +
                "id=" + id +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", createdAt=" + createdAt +
                ", itemCount=" + getItemCount() +
                '}';
    }
}
