package com.shopfusion.dao.impl;

import com.shopfusion.dao.CartDAO;
import com.shopfusion.model.Cart;
import com.shopfusion.model.CartItem;
import com.shopfusion.model.ProductVariant;
import com.shopfusion.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAOImpl implements CartDAO {

    @Override
    public Cart findActiveCartByUserId(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }

        String sql = """
            SELECT id, user_id, status, created_at, updated_at
            FROM carts
            WHERE user_id = ? AND status = 'ACTIVE'
            ORDER BY id DESC
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cart cart = new Cart();
                    cart.setId(rs.getLong("id"));
                    cart.setUserId(rs.getLong("user_id"));
                    cart.setStatus(rs.getString("status"));
                    Timestamp ca = rs.getTimestamp("created_at");
                    if (ca != null) cart.setCreatedAt(ca.toLocalDateTime());
                    Timestamp ua = rs.getTimestamp("updated_at");
                    if (ua != null) cart.setUpdatedAt(ua.toLocalDateTime());
                    return cart;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Long createCart(Long userId) {
        if (userId == null || userId <= 0) {
            return null;
        }

        String sql = "INSERT INTO carts (user_id, status) VALUES (?, 'ACTIVE')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, userId);
            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getLong(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public CartItem findCartItem(Long cartId, Long variantId) {
        if (cartId == null || variantId == null) {
            return null;
        }

        String sql = """
            SELECT id, cart_id, variant_id, quantity, unit_price, added_at, updated_at
            FROM cart_items
            WHERE cart_id = ? AND variant_id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cartId);
            ps.setLong(2, variantId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBasicCartItem(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public CartItem findCartItemById(Long cartItemId) {
        if (cartItemId == null || cartItemId <= 0) {
            return null;
        }

        String sql = """
            SELECT id, cart_id, variant_id, quantity, unit_price, added_at, updated_at
            FROM cart_items
            WHERE id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cartItemId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapBasicCartItem(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean addCartItem(Long cartId, Long variantId, int quantity, BigDecimal unitPrice) {
        if (cartId == null || variantId == null || quantity <= 0) {
            return false;
        }

        String sql = """
            INSERT INTO cart_items (cart_id, variant_id, quantity, unit_price)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cartId);
            ps.setLong(2, variantId);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, unitPrice != null ? unitPrice : BigDecimal.ZERO);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean updateCartItemQuantity(Long cartItemId, int quantity) {
        if (cartItemId == null || quantity <= 0) {
            return false;
        }

        String sql = "UPDATE cart_items SET quantity = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setLong(2, cartItemId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean removeCartItem(Long cartItemId, Long cartId) {
        if (cartItemId == null || cartId == null) {
            return false;
        }

        String sql = "DELETE FROM cart_items WHERE id = ? AND cart_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cartItemId);
            ps.setLong(2, cartId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean clearCart(Long cartId) {
        if (cartId == null) {
            return false;
        }

        String sql = "DELETE FROM cart_items WHERE cart_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cartId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public List<CartItem> getCartItemsWithDetails(Long cartId) {
        List<CartItem> items = new ArrayList<>();
        if (cartId == null) {
            return items;
        }

        String sql = """
            SELECT ci.id AS item_id,
                   ci.cart_id,
                   ci.variant_id,
                   ci.quantity,
                   ci.unit_price,
                   ci.added_at,
                   ci.updated_at,
                   pv.product_id,
                   p.name AS product_name,
                   b.name AS brand_name,
                   pv.sku,
                   pv.size,
                   pv.color,
                   COALESCE(inv.available_quantity, 0) AS available_quantity,
                   pi.image_url
            FROM cart_items ci
            JOIN product_variants pv ON ci.variant_id = pv.id
            JOIN products p ON pv.product_id = p.id
            LEFT JOIN brands b ON p.brand_id = b.id
            LEFT JOIN inventory inv ON pv.id = inv.variant_id
            LEFT JOIN (
                SELECT product_id, image_url,
                       ROW_NUMBER() OVER(PARTITION BY product_id ORDER BY is_primary DESC, display_order ASC, id ASC) AS rn
                FROM product_images
            ) pi ON p.id = pi.product_id AND pi.rn = 1
            WHERE ci.cart_id = ?
            ORDER BY ci.added_at DESC, ci.id DESC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItem item = new CartItem();
                    item.setId(rs.getLong("item_id"));
                    item.setCartId(rs.getLong("cart_id"));
                    item.setVariantId(rs.getLong("variant_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));

                    Timestamp aa = rs.getTimestamp("added_at");
                    if (aa != null) item.setAddedAt(aa.toLocalDateTime());
                    Timestamp ua = rs.getTimestamp("updated_at");
                    if (ua != null) item.setUpdatedAt(ua.toLocalDateTime());

                    item.setProductId(rs.getLong("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setBrandName(rs.getString("brand_name"));
                    item.setSku(rs.getString("sku"));
                    item.setSize(rs.getString("size"));
                    item.setColor(rs.getString("color"));
                    item.setAvailableQuantity(rs.getInt("available_quantity"));
                    item.setImageUrl(rs.getString("image_url"));

                    items.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    @Override
    public int getCartTotalQuantity(Long cartId) {
        if (cartId == null) {
            return 0;
        }

        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE cart_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public ProductVariant findVariantWithInventory(Long variantId) {
        if (variantId == null || variantId <= 0) {
            return null;
        }

        String sql = """
            SELECT pv.id, pv.product_id, pv.sku, pv.size, pv.color, pv.color_code,
                   pv.price, pv.discount_price, pv.weight, pv.status,
                   COALESCE(inv.available_quantity, 0) AS available_quantity
            FROM product_variants pv
            LEFT JOIN inventory inv ON pv.id = inv.variant_id
            WHERE pv.id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ProductVariant pv = new ProductVariant();
                    pv.setId(rs.getLong("id"));
                    pv.setProductId(rs.getLong("product_id"));
                    pv.setSku(rs.getString("sku"));
                    pv.setSize(rs.getString("size"));
                    pv.setColor(rs.getString("color"));
                    pv.setColorCode(rs.getString("color_code"));
                    pv.setPrice(rs.getBigDecimal("price"));
                    pv.setDiscountPrice(rs.getBigDecimal("discount_price"));
                    pv.setWeight(rs.getBigDecimal("weight"));
                    pv.setStatus(rs.getString("status"));
                    pv.setAvailableQuantity(rs.getInt("available_quantity"));
                    return pv;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private CartItem mapBasicCartItem(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setId(rs.getLong("id"));
        item.setCartId(rs.getLong("cart_id"));
        item.setVariantId(rs.getLong("variant_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setUnitPrice(rs.getBigDecimal("unit_price"));
        Timestamp aa = rs.getTimestamp("added_at");
        if (aa != null) item.setAddedAt(aa.toLocalDateTime());
        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) item.setUpdatedAt(ua.toLocalDateTime());
        return item;
    }
}
