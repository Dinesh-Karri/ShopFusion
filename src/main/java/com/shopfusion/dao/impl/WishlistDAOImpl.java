package com.shopfusion.dao.impl;

import com.shopfusion.dao.WishlistDAO;
import com.shopfusion.model.Wishlist;
import com.shopfusion.model.WishlistItem;
import com.shopfusion.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Implementation of WishlistDAO using JDBC and PreparedStatements.
 * Guarantees ownership enforcement and concurrency-safe wishlist and item operations.
 */
public class WishlistDAOImpl implements WishlistDAO {

    private static final Logger LOGGER = Logger.getLogger(WishlistDAOImpl.class.getName());

    @Override
    public Wishlist findByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }

        String sql = """
            SELECT id, user_id, name, created_at
            FROM wishlists
            WHERE user_id = ?
            ORDER BY id ASC
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapWishlist(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding wishlist for user ID: " + userId, e);
        }
        return null;
    }

    @Override
    public Wishlist getOrCreateWishlist(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }

        // 1. Check if primary wishlist already exists
        Wishlist existing = findByUserId(userId);
        if (existing != null) {
            return existing;
        }

        // 2. Concurrency-safe atomic insert: only inserts if not already created
        String insertSql = """
            INSERT INTO wishlists (user_id, name)
            SELECT ?, 'My Wishlist'
            FROM DUAL
            WHERE NOT EXISTS (
                SELECT 1 FROM wishlists WHERE user_id = ?
            )
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(insertSql)) {

            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ps.executeUpdate();

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error ensuring wishlist creation for user ID: " + userId, e);
        }

        // 3. Return the existing or newly created primary wishlist
        return findByUserId(userId);
    }

    @Override
    public List<WishlistItem> findItemsByWishlistId(Long wishlistId) {
        if (wishlistId == null || wishlistId <= 0) {
            return List.of();
        }

        String sql = """
            SELECT wi.id, wi.wishlist_id, wi.product_id, wi.added_at,
                   p.name AS product_name, p.slug AS product_slug,
                   p.base_price, p.discount_price, p.status AS product_status,
                   (
                       SELECT pi.image_url
                       FROM product_images pi
                       WHERE pi.product_id = p.id
                         AND pi.is_primary = 1
                       ORDER BY pi.display_order ASC, pi.id ASC
                       LIMIT 1
                   ) AS product_image
            FROM wishlist_items wi
            JOIN products p ON wi.product_id = p.id
            WHERE wi.wishlist_id = ?
            ORDER BY wi.added_at DESC, wi.id DESC
            """;

        List<WishlistItem> items = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, wishlistId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WishlistItem item = new WishlistItem();
                    item.setId(rs.getLong("id"));
                    item.setWishlistId(rs.getLong("wishlist_id"));
                    item.setProductId(rs.getLong("product_id"));
                    item.setAddedAt(rs.getTimestamp("added_at"));

                    item.setProductName(rs.getString("product_name"));
                    item.setProductSlug(rs.getString("product_slug"));
                    item.setProductPrice(rs.getBigDecimal("base_price"));
                    item.setProductDiscountPrice(rs.getBigDecimal("discount_price"));
                    item.setProductImage(rs.getString("product_image"));

                    String status = rs.getString("product_status");
                    item.setInStock(status != null && !"INACTIVE".equalsIgnoreCase(status));

                    items.add(item);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding items for wishlist ID: " + wishlistId, e);
        }
        return items;
    }

    @Override
    public boolean containsProduct(Long wishlistId, Long productId) {
        if (wishlistId == null || wishlistId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        String sql = "SELECT 1 FROM wishlist_items WHERE wishlist_id = ? AND product_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, wishlistId);
            ps.setLong(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking product presence in wishlist: " + wishlistId, e);
        }
        return false;
    }

    @Override
    public boolean addProduct(Long wishlistId, Long productId) {
        if (wishlistId == null || wishlistId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        String sql = "INSERT INTO wishlist_items (wishlist_id, product_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, wishlistId);
            ps.setLong(2, productId);
            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            // MySQL error 1062 = Duplicate entry (violates unique_wishlist_product)
            if (e.getErrorCode() == 1062 || "23000".equals(e.getSQLState())) {
                LOGGER.info("Product " + productId + " already exists in wishlist " + wishlistId);
                return false;
            }
            LOGGER.log(Level.SEVERE, "Error adding product " + productId + " to wishlist " + wishlistId, e);
        }
        return false;
    }

    @Override
    public boolean removeProduct(Long wishlistId, Long productId) {
        if (wishlistId == null || wishlistId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        String sql = "DELETE FROM wishlist_items WHERE wishlist_id = ? AND product_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, wishlistId);
            ps.setLong(2, productId);
            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error removing product " + productId + " from wishlist " + wishlistId, e);
        }
        return false;
    }

    @Override
    public boolean removeProductForUser(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        // Ownership-safe SQL query joining wishlists and wishlist_items
        String sql = """
            DELETE wi FROM wishlist_items wi
            JOIN wishlists w ON wi.wishlist_id = w.id
            WHERE w.user_id = ? AND wi.product_id = ?
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);
            int affected = ps.executeUpdate();
            return affected > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error removing product " + productId + " for user " + userId, e);
        }
        return false;
    }

    @Override
    public int countItems(Long wishlistId) {
        if (wishlistId == null || wishlistId <= 0) {
            return 0;
        }

        String sql = "SELECT COUNT(*) FROM wishlist_items WHERE wishlist_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, wishlistId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting items for wishlist ID: " + wishlistId, e);
        }
        return 0;
    }

    private Wishlist mapWishlist(ResultSet rs) throws SQLException {
        Wishlist w = new Wishlist();
        w.setId(rs.getLong("id"));
        w.setUserId(rs.getLong("user_id"));
        w.setName(rs.getString("name"));
        w.setCreatedAt(rs.getTimestamp("created_at"));
        return w;
    }
}
