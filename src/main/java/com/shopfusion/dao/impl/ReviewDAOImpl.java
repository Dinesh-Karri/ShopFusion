package com.shopfusion.dao.impl;

import com.shopfusion.dao.ReviewDAO;
import com.shopfusion.model.Order;
import com.shopfusion.model.ProductReview;
import com.shopfusion.model.RatingSummary;
import com.shopfusion.model.ReviewImage;
import com.shopfusion.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of ReviewDAO.
 * Interacts with `product_reviews` and `review_images` tables.
 */
public class ReviewDAOImpl implements ReviewDAO {

    private static final Logger LOGGER = Logger.getLogger(ReviewDAOImpl.class.getName());

    @Override
    public Long createReview(Connection conn, ProductReview review) throws SQLException {
        if (review == null) {
            throw new IllegalArgumentException("Review cannot be null");
        }

        // New reviews MUST always start as PENDING for moderation safety
        String sql = """
            INSERT INTO product_reviews (
                product_id, user_id, order_id, rating, review_text, status
            ) VALUES (?, ?, ?, ?, ?, 'PENDING')
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, review.getProductId());
            ps.setLong(2, review.getUserId());
            if (review.getOrderId() != null && review.getOrderId() > 0) {
                ps.setLong(3, review.getOrderId());
            } else {
                ps.setNull(3, Types.BIGINT);
            }
            ps.setInt(4, review.getRating());
            ps.setString(5, review.getReviewText());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        review.setId(generatedId);
                        review.setStatus(ProductReview.STATUS_PENDING);
                        return generatedId;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public Long createReview(ProductReview review) {
        try (Connection conn = DBConnection.getConnection()) {
            return createReview(conn, review);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating product review", e);
            return null;
        }
    }

    @Override
    public List<ProductReview> findApprovedReviewsByProductId(Long productId) {
        if (productId == null || productId <= 0) {
            return Collections.emptyList();
        }

        List<ProductReview> reviews = new ArrayList<>();
        String sql = """
            SELECT pr.id, pr.product_id, pr.user_id, pr.order_id, pr.rating, pr.review_text,
                   pr.status, pr.created_at, pr.updated_at,
                   u.name AS user_name, u.email AS user_email
            FROM product_reviews pr
            LEFT JOIN users u ON pr.user_id = u.id
            WHERE pr.product_id = ?
              AND pr.status = 'APPROVED'
            ORDER BY pr.created_at DESC, pr.id DESC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductReview review = mapReview(rs);
                    reviews.add(review);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching approved reviews for product: " + productId, e);
        }

        // Populate attached images for each approved review
        for (ProductReview review : reviews) {
            review.setReviewImages(findReviewImagesByReviewId(review.getId()));
        }

        return reviews;
    }

    @Override
    public ProductReview findReviewByUserAndProduct(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return null;
        }

        String sql = """
            SELECT pr.id, pr.product_id, pr.user_id, pr.order_id, pr.rating, pr.review_text,
                   pr.status, pr.created_at, pr.updated_at,
                   u.name AS user_name, u.email AS user_email
            FROM product_reviews pr
            LEFT JOIN users u ON pr.user_id = u.id
            WHERE pr.user_id = ?
              AND pr.product_id = ?
            ORDER BY pr.created_at DESC, pr.id DESC
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ProductReview review = mapReview(rs);
                    review.setReviewImages(findReviewImagesByReviewId(review.getId()));
                    return review;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding review for user " + userId + " and product " + productId, e);
        }
        return null;
    }

    @Override
    public Order findDeliveredOrderForUserProduct(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return null;
        }

        // Trace: order_items.variant_id -> product_variants.id -> product_variants.product_id
        String sql = """
            SELECT o.id, o.order_number, o.user_id, o.coupon_id, o.subtotal, o.discount_amount,
                   o.shipping_amount, o.tax_amount, o.total_amount, o.order_status, o.payment_status,
                   o.created_at, o.updated_at
            FROM orders o
            JOIN order_items oi ON o.id = oi.order_id
            JOIN product_variants pv ON oi.variant_id = pv.id
            WHERE o.user_id = ?
              AND pv.product_id = ?
              AND o.order_status = 'DELIVERED'
            ORDER BY o.created_at DESC, o.id DESC
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error verifying delivered order for user " + userId + " and product " + productId, e);
        }
        return null;
    }

    @Override
    public boolean hasUserPurchasedProduct(Long userId, Long productId) {
        if (userId == null || userId <= 0 || productId == null || productId <= 0) {
            return false;
        }

        String sql = """
            SELECT 1
            FROM orders o
            JOIN order_items oi ON o.id = oi.order_id
            JOIN product_variants pv ON oi.variant_id = pv.id
            WHERE o.user_id = ?
              AND pv.product_id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error checking if user purchased product: " + productId, e);
        }
        return false;
    }

    @Override
    public Long createReviewImage(Connection conn, ReviewImage image) throws SQLException {
        if (image == null) {
            throw new IllegalArgumentException("ReviewImage cannot be null");
        }

        String sql = """
            INSERT INTO review_images (
                review_id, image_url, display_order
            ) VALUES (?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, image.getReviewId());
            ps.setString(2, image.getImageUrl());
            ps.setInt(3, image.getDisplayOrder() != null ? image.getDisplayOrder() : 0);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        image.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public Long createReviewImage(ReviewImage image) {
        try (Connection conn = DBConnection.getConnection()) {
            return createReviewImage(conn, image);
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating review image", e);
            return null;
        }
    }

    @Override
    public RatingSummary getRatingSummary(Long productId) {
        RatingSummary summary = new RatingSummary(productId);
        if (productId == null || productId <= 0) {
            return summary;
        }

        String sql = """
            SELECT
                COALESCE(AVG(rating), 0) AS avg_rating,
                COUNT(*) AS total_count,
                COUNT(CASE WHEN rating = 5 THEN 1 END) AS count_5,
                COUNT(CASE WHEN rating = 4 THEN 1 END) AS count_4,
                COUNT(CASE WHEN rating = 3 THEN 1 END) AS count_3,
                COUNT(CASE WHEN rating = 2 THEN 1 END) AS count_2,
                COUNT(CASE WHEN rating = 1 THEN 1 END) AS count_1
            FROM product_reviews
            WHERE product_id = ?
              AND status = 'APPROVED'
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    summary.setAverageRating(rs.getBigDecimal("avg_rating"));
                    summary.setTotalReviews(rs.getInt("total_count"));
                    summary.setFiveStarCount(rs.getInt("count_5"));
                    summary.setFourStarCount(rs.getInt("count_4"));
                    summary.setThreeStarCount(rs.getInt("count_3"));
                    summary.setTwoStarCount(rs.getInt("count_2"));
                    summary.setOneStarCount(rs.getInt("count_1"));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error calculating rating summary for product " + productId, e);
        }

        return summary;
    }

    @Override
    public List<ReviewImage> findReviewImagesByReviewId(Long reviewId) {
        if (reviewId == null || reviewId <= 0) {
            return Collections.emptyList();
        }

        List<ReviewImage> images = new ArrayList<>();
        String sql = """
            SELECT id, review_id, image_url, display_order, created_at
            FROM review_images
            WHERE review_id = ?
            ORDER BY display_order ASC, id ASC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, reviewId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReviewImage img = new ReviewImage();
                    img.setId(rs.getLong("id"));
                    img.setReviewId(rs.getLong("review_id"));
                    img.setImageUrl(rs.getString("image_url"));
                    img.setDisplayOrder(rs.getInt("display_order"));
                    img.setCreatedAt(rs.getTimestamp("created_at"));
                    images.add(img);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching images for review " + reviewId, e);
        }
        return images;
    }

    @Override
    public ProductReview findReviewById(Long reviewId) {
        if (reviewId == null || reviewId <= 0) {
            return null;
        }

        String sql = """
            SELECT pr.id, pr.product_id, pr.user_id, pr.order_id, pr.rating, pr.review_text,
                   pr.status, pr.created_at, pr.updated_at,
                   u.name AS user_name, u.email AS user_email
            FROM product_reviews pr
            LEFT JOIN users u ON pr.user_id = u.id
            WHERE pr.id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, reviewId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ProductReview review = mapReview(rs);
                    review.setReviewImages(findReviewImagesByReviewId(review.getId()));
                    return review;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching review by id " + reviewId, e);
        }
        return null;
    }

    // -------------------------------------------------------------------------
    // Helper Mappers
    // -------------------------------------------------------------------------

    private ProductReview mapReview(ResultSet rs) throws SQLException {
        ProductReview review = new ProductReview();
        review.setId(rs.getLong("id"));
        review.setProductId(rs.getLong("product_id"));
        review.setUserId(rs.getLong("user_id"));

        long orderId = rs.getLong("order_id");
        if (!rs.wasNull()) {
            review.setOrderId(orderId);
            review.setVerifiedPurchase(orderId > 0);
        } else {
            review.setOrderId(null);
            review.setVerifiedPurchase(false);
        }

        review.setRating(rs.getInt("rating"));
        review.setReviewText(rs.getString("review_text"));
        review.setStatus(rs.getString("status"));
        review.setCreatedAt(rs.getTimestamp("created_at"));
        review.setUpdatedAt(rs.getTimestamp("updated_at"));

        review.setUserName(rs.getString("user_name"));
        review.setUserEmail(rs.getString("user_email"));
        return review;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setId(rs.getLong("id"));
        o.setOrderNumber(rs.getString("order_number"));
        o.setUserId(rs.getLong("user_id"));
        long couponId = rs.getLong("coupon_id");
        if (!rs.wasNull()) {
            o.setCouponId(couponId);
        }
        o.setSubtotal(rs.getBigDecimal("subtotal"));
        o.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        o.setShippingAmount(rs.getBigDecimal("shipping_amount"));
        o.setTaxAmount(rs.getBigDecimal("tax_amount"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setPaymentStatus(rs.getString("payment_status"));
        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) o.setCreatedAt(ca.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) o.setUpdatedAt(ua.toLocalDateTime());
        return o;
    }

    @Override
    public List<ProductReview> findPendingReviews() {
        String sql = """
            SELECT pr.id, pr.product_id, pr.user_id, pr.order_id, pr.rating, pr.review_text,
                   pr.status, pr.created_at, pr.updated_at,
                   p.name AS product_name,
                   u.name AS user_name, u.email AS user_email,
                   o.order_number
            FROM product_reviews pr
            JOIN products p ON pr.product_id = p.id
            JOIN users u ON pr.user_id = u.id
            LEFT JOIN orders o ON pr.order_id = o.id
            WHERE pr.status = 'PENDING'
            ORDER BY pr.created_at DESC, pr.id DESC
            """;

        List<ProductReview> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ProductReview review = mapAdminReview(rs);
                review.setReviewImages(findReviewImagesByReviewId(review.getId()));
                list.add(review);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error fetching pending reviews for admin", e);
        }
        return list;
    }

    @Override
    public int countPendingReviews() {
        String sql = "SELECT COUNT(*) FROM product_reviews WHERE status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error counting pending reviews", e);
        }
        return 0;
    }

    @Override
    public boolean updateReviewStatus(Long reviewId, String oldStatus, String newStatus) {
        if (reviewId == null || reviewId <= 0 || oldStatus == null || newStatus == null) {
            return false;
        }

        String sql = """
            UPDATE product_reviews
            SET status = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
              AND status = ?
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, newStatus);
            ps.setLong(2, reviewId);
            ps.setString(3, oldStatus);

            int affected = ps.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating status for review ID: " + reviewId, e);
            return false;
        }
    }

    @Override
    public ProductReview findReviewDetailsForAdmin(Long reviewId) {
        if (reviewId == null || reviewId <= 0) {
            return null;
        }

        String sql = """
            SELECT pr.id, pr.product_id, pr.user_id, pr.order_id, pr.rating, pr.review_text,
                   pr.status, pr.created_at, pr.updated_at,
                   p.name AS product_name,
                   u.name AS user_name, u.email AS user_email,
                   o.order_number
            FROM product_reviews pr
            JOIN products p ON pr.product_id = p.id
            JOIN users u ON pr.user_id = u.id
            LEFT JOIN orders o ON pr.order_id = o.id
            WHERE pr.id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ProductReview review = mapAdminReview(rs);
                    review.setReviewImages(findReviewImagesByReviewId(review.getId()));
                    return review;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding review details for admin: " + reviewId, e);
        }
        return null;
    }

    private ProductReview mapAdminReview(ResultSet rs) throws SQLException {
        ProductReview review = new ProductReview();
        review.setId(rs.getLong("id"));
        review.setProductId(rs.getLong("product_id"));
        review.setUserId(rs.getLong("user_id"));

        long orderId = rs.getLong("order_id");
        if (!rs.wasNull()) {
            review.setOrderId(orderId);
            review.setVerifiedPurchase(orderId > 0);
        } else {
            review.setOrderId(null);
            review.setVerifiedPurchase(false);
        }

        review.setRating(rs.getInt("rating"));
        review.setReviewText(rs.getString("review_text"));
        review.setStatus(rs.getString("status"));
        review.setCreatedAt(rs.getTimestamp("created_at"));
        review.setUpdatedAt(rs.getTimestamp("updated_at"));

        review.setProductName(rs.getString("product_name"));
        review.setUserName(rs.getString("user_name"));
        review.setUserEmail(rs.getString("user_email"));
        review.setOrderNumber(rs.getString("order_number"));
        return review;
    }

    @Override
    public List<ProductReview> findReviewsByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }

        String sql = """
            SELECT pr.id, pr.product_id, pr.user_id, pr.order_id, pr.rating, pr.review_text,
                   pr.status, pr.created_at, pr.updated_at,
                   p.name AS product_name,
                   (
                       SELECT pi.image_url
                       FROM product_images pi
                       WHERE pi.product_id = p.id
                         AND pi.is_primary = 1
                       ORDER BY pi.display_order ASC, pi.id ASC
                       LIMIT 1
                   ) AS product_image,
                   o.order_number
            FROM product_reviews pr
            JOIN products p ON pr.product_id = p.id
            LEFT JOIN orders o ON pr.order_id = o.id
            WHERE pr.user_id = ?
            ORDER BY pr.created_at DESC, pr.id DESC
            """;

        List<ProductReview> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductReview review = new ProductReview();
                    review.setId(rs.getLong("id"));
                    review.setProductId(rs.getLong("product_id"));
                    review.setUserId(rs.getLong("user_id"));

                    long orderId = rs.getLong("order_id");
                    if (!rs.wasNull()) {
                        review.setOrderId(orderId);
                        review.setVerifiedPurchase(orderId > 0);
                    } else {
                        review.setOrderId(null);
                        review.setVerifiedPurchase(false);
                    }

                    review.setRating(rs.getInt("rating"));
                    review.setReviewText(rs.getString("review_text"));
                    review.setStatus(rs.getString("status"));
                    review.setCreatedAt(rs.getTimestamp("created_at"));
                    review.setUpdatedAt(rs.getTimestamp("updated_at"));

                    review.setProductName(rs.getString("product_name"));
                    review.setProductImage(rs.getString("product_image"));
                    review.setOrderNumber(rs.getString("order_number"));

                    review.setReviewImages(findReviewImagesByReviewId(review.getId()));
                    list.add(review);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding reviews for user ID: " + userId, e);
        }
        return list;
    }
}

