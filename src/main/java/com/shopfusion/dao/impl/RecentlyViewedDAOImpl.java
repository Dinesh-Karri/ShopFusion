package com.shopfusion.dao.impl;

import com.shopfusion.dao.RecentlyViewedDAO;
import com.shopfusion.model.RecentlyViewedProduct;
import com.shopfusion.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of RecentlyViewedDAO.
 *
 * Enforces:
 * - 100% PreparedStatement usage (zero SQL string concatenation)
 * - Atomic MySQL upsert (INSERT ... ON DUPLICATE KEY UPDATE viewed_at = CURRENT_TIMESTAMP)
 * - Strict ownership scoping by user_id
 * - Positive ID parameter validation
 */
public class RecentlyViewedDAOImpl implements RecentlyViewedDAO {

    private static final Logger LOGGER = Logger.getLogger(RecentlyViewedDAOImpl.class.getName());

    @Override
    public boolean recordProductView(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        String sql = "INSERT INTO recently_viewed_products (user_id, product_id, viewed_at) " +
                "VALUES (?, ?, CURRENT_TIMESTAMP) " +
                "ON DUPLICATE KEY UPDATE viewed_at = CURRENT_TIMESTAMP";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            int affectedRows = ps.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error recording product view for user " + userId + " and product " + productId, e);
            return false;
        }
    }

    @Override
    public List<RecentlyViewedProduct> findRecentlyViewedByUserId(Long userId, int limit) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }

        int boundedLimit = (limit <= 0) ? 10 : Math.min(limit, 50);

        String sql = "SELECT rvp.id, rvp.user_id, rvp.product_id, rvp.viewed_at, " +
                "p.name AS product_name, p.slug AS product_slug, " +
                "p.base_price AS product_price, p.discount_price AS product_discount_price, " +
                "pi.image_url AS product_image, " +
                "b.name AS brand_name, c.name AS category_name, " +
                "COALESCE(review_summary.avg_rating, 0.0) AS avg_rating, " +
                "COALESCE(review_summary.review_count, 0) AS review_count, " +
                "COALESCE(stock_summary.total_stock, 0) AS total_stock " +
                "FROM recently_viewed_products rvp " +
                "JOIN products p ON rvp.product_id = p.id " +
                "LEFT JOIN brands b ON p.brand_id = b.id " +
                "LEFT JOIN categories c ON p.category_id = c.id " +
                "LEFT JOIN product_images pi ON p.id = pi.product_id AND pi.is_primary = 1 " +
                "LEFT JOIN ( " +
                "    SELECT product_id, AVG(rating) AS avg_rating, COUNT(*) AS review_count " +
                "    FROM product_reviews " +
                "    WHERE status = 'APPROVED' " +
                "    GROUP BY product_id " +
                ") review_summary ON p.id = review_summary.product_id " +
                "LEFT JOIN ( " +
                "    SELECT pv.product_id, SUM(COALESCE(inv.available_quantity, 0)) AS total_stock " +
                "    FROM product_variants pv " +
                "    LEFT JOIN inventory inv ON pv.id = inv.variant_id " +
                "    WHERE pv.status = 'ACTIVE' " +
                "    GROUP BY pv.product_id " +
                ") stock_summary ON p.id = stock_summary.product_id " +
                "WHERE rvp.user_id = ? " +
                "ORDER BY rvp.viewed_at DESC " +
                "LIMIT ?";

        List<RecentlyViewedProduct> items = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setInt(2, boundedLimit);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RecentlyViewedProduct item = new RecentlyViewedProduct();
                    item.setId(rs.getLong("id"));
                    item.setUserId(rs.getLong("user_id"));
                    item.setProductId(rs.getLong("product_id"));
                    item.setViewedAt(rs.getTimestamp("viewed_at"));

                    item.setProductName(rs.getString("product_name"));
                    item.setProductSlug(rs.getString("product_slug"));
                    item.setProductPrice(rs.getBigDecimal("product_price"));
                    item.setProductDiscountPrice(rs.getBigDecimal("product_discount_price"));
                    item.setProductImage(rs.getString("product_image"));
                    item.setBrandName(rs.getString("brand_name"));
                    item.setCategoryName(rs.getString("category_name"));
                    item.setAverageRating(rs.getBigDecimal("avg_rating"));
                    item.setReviewCount(rs.getInt("review_count"));

                    int totalStock = rs.getInt("total_stock");
                    item.setInStock(totalStock > 0);

                    items.add(item);
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding recently viewed products for user " + userId, e);
        }

        return items;
    }

    @Override
    public boolean removeProductView(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        String sql = "DELETE FROM recently_viewed_products WHERE user_id = ? AND product_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error removing product view for user " + userId + " and product " + productId, e);
            return false;
        }
    }

    @Override
    public boolean clearRecentlyViewed(Long userId) {
        if (userId == null || userId <= 0) {
            return false;
        }

        String sql = "DELETE FROM recently_viewed_products WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error clearing recently viewed products for user " + userId, e);
            return false;
        }
    }

    @Override
    public int countRecentlyViewed(Long userId) {
        if (userId == null || userId <= 0) {
            return 0;
        }

        String sql = "SELECT COUNT(*) FROM recently_viewed_products WHERE user_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting recently viewed products for user " + userId, e);
        }

        return 0;
    }
}
