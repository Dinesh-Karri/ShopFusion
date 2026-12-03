package com.shopfusion.dao.impl;

import com.shopfusion.dao.OrderDAO;
import com.shopfusion.model.Order;
import com.shopfusion.model.OrderAddress;
import com.shopfusion.model.OrderItem;
import com.shopfusion.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAOImpl implements OrderDAO {

    @Override
    public Long createOrder(Connection conn, Order order) throws SQLException {
        String sql = """
            INSERT INTO orders (
                order_number, user_id, coupon_id, subtotal,
                discount_amount, shipping_amount, tax_amount, total_amount,
                order_status, payment_status
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getOrderNumber());
            ps.setLong(2, order.getUserId());
            if (order.getCouponId() != null) {
                ps.setLong(3, order.getCouponId());
            } else {
                ps.setNull(3, Types.BIGINT);
            }
            ps.setBigDecimal(4, order.getSubtotal() != null ? order.getSubtotal() : BigDecimal.ZERO);
            ps.setBigDecimal(5, order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);
            ps.setBigDecimal(6, order.getShippingAmount() != null ? order.getShippingAmount() : BigDecimal.ZERO);
            ps.setBigDecimal(7, order.getTaxAmount() != null ? order.getTaxAmount() : BigDecimal.ZERO);
            ps.setBigDecimal(8, order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO);
            ps.setString(9, order.getOrderStatus() != null ? order.getOrderStatus() : "PLACED");
            ps.setString(10, order.getPaymentStatus() != null ? order.getPaymentStatus() : "PENDING");

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        order.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public boolean createOrderItem(Connection conn, OrderItem item) throws SQLException {
        String sql = """
            INSERT INTO order_items (
                order_id, variant_id, product_name, sku,
                quantity, unit_price, discount_amount, total_price
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, item.getOrderId());
            ps.setLong(2, item.getVariantId());
            ps.setString(3, item.getProductName());
            ps.setString(4, item.getSku());
            ps.setInt(5, item.getQuantity());
            ps.setBigDecimal(6, item.getUnitPrice());
            ps.setBigDecimal(7, item.getDiscountAmount() != null ? item.getDiscountAmount() : BigDecimal.ZERO);
            ps.setBigDecimal(8, item.getTotalPrice());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        item.setId(rs.getLong(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean createOrderAddress(Connection conn, OrderAddress address) throws SQLException {
        String sql = """
            INSERT INTO order_addresses (
                order_id, full_name, phone, address_line1, address_line2,
                city, state, pincode, country, address_type
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, address.getOrderId());
            ps.setString(2, address.getFullName());
            ps.setString(3, address.getPhone());
            ps.setString(4, address.getAddressLine1());
            ps.setString(5, address.getAddressLine2());
            ps.setString(6, address.getCity());
            ps.setString(7, address.getState());
            ps.setString(8, address.getPincode());
            ps.setString(9, address.getCountry() != null ? address.getCountry() : "India");
            ps.setString(10, address.getAddressType() != null ? address.getAddressType() : "HOME");

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        address.setId(rs.getLong(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public int lockAndGetAvailableStock(Connection conn, Long variantId) throws SQLException {
        String sql = "SELECT available_quantity FROM inventory WHERE variant_id = ? FOR UPDATE";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("available_quantity");
                }
            }
        }
        return -1;
    }

    @Override
    public boolean deductInventory(Connection conn, Long variantId, int quantity) throws SQLException {
        String sql = """
            UPDATE inventory
            SET available_quantity = available_quantity - ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE variant_id = ? AND available_quantity >= ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, variantId);
            ps.setInt(3, quantity);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean recordInventoryMovement(Connection conn, Long variantId, String movementType,
                                           int quantity, String refType, Long refId, String notes) throws SQLException {
        String sql = """
            INSERT INTO inventory_movements (
                variant_id, movement_type, quantity, reference_type, reference_id, notes
            ) VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, variantId);
            ps.setString(2, movementType != null ? movementType : "SALE");
            ps.setInt(3, quantity);
            ps.setString(4, refType);
            if (refId != null) {
                ps.setLong(5, refId);
            } else {
                ps.setNull(5, Types.BIGINT);
            }
            ps.setString(6, notes);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean markCartOrdered(Connection conn, Long cartId) throws SQLException {
        String sql = "UPDATE carts SET status = 'ORDERED', updated_at = CURRENT_TIMESTAMP WHERE id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, cartId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean orderNumberExists(Connection conn, String orderNumber) throws SQLException {
        String sql = "SELECT 1 FROM orders WHERE order_number = ? LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean updatePaymentAndOrderStatus(Connection conn, Long orderId, String paymentStatus, String orderStatus) throws SQLException {
        if (orderId == null) {
            return false;
        }

        String sql = """
            UPDATE orders
            SET payment_status = ?,
                order_status = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paymentStatus);
            ps.setString(2, orderStatus);
            ps.setLong(3, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateOrderStatus(Connection conn, Long orderId, String orderStatus) throws SQLException {
        if (orderId == null || orderStatus == null) return false;
        String sql = "UPDATE orders SET order_status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderStatus.trim().toUpperCase());
            ps.setLong(2, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Order findOrderByIdForUpdate(Connection conn, Long orderId, Long userId) throws SQLException {
        if (orderId == null) return null;
        String sql = """
            SELECT id, order_number, user_id, coupon_id, subtotal, discount_amount,
                   shipping_amount, tax_amount, total_amount, order_status, payment_status,
                   created_at, updated_at
            FROM orders
            WHERE id = ? AND (? IS NULL OR user_id = ?)
            FOR UPDATE
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            if (userId != null) {
                ps.setLong(2, userId);
                ps.setLong(3, userId);
            } else {
                ps.setNull(2, Types.BIGINT);
                ps.setNull(3, Types.BIGINT);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Order findOrderById(Connection conn, Long orderId, Long userId) throws SQLException {
        if (orderId == null) return null;
        String sql = """
            SELECT id, order_number, user_id, coupon_id, subtotal, discount_amount,
                   shipping_amount, tax_amount, total_amount, order_status, payment_status,
                   created_at, updated_at
            FROM orders
            WHERE id = ? AND (? IS NULL OR user_id = ?)
            LIMIT 1
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            if (userId != null) {
                ps.setLong(2, userId);
                ps.setLong(3, userId);
            } else {
                ps.setNull(2, Types.BIGINT);
                ps.setNull(3, Types.BIGINT);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<OrderItem> findOrderItemsByOrderId(Connection conn, Long orderId) throws SQLException {
        List<OrderItem> list = new ArrayList<>();
        if (orderId == null) return list;
        String sql = """
            SELECT id, order_id, variant_id, product_name, sku,
                   quantity, unit_price, discount_amount, total_price, created_at
            FROM order_items
            WHERE order_id = ?
            ORDER BY id ASC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getLong("id"));
                    item.setOrderId(rs.getLong("order_id"));
                    item.setVariantId(rs.getLong("variant_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setSku(rs.getString("sku"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setDiscountAmount(rs.getBigDecimal("discount_amount"));
                    item.setTotalPrice(rs.getBigDecimal("total_price"));
                    Timestamp ca = rs.getTimestamp("created_at");
                    if (ca != null) item.setCreatedAt(ca.toLocalDateTime());
                    list.add(item);
                }
            }
        }
        return list;
    }

    @Override
    public boolean restoreInventory(Connection conn, Long variantId, int quantity) throws SQLException {
        if (variantId == null || quantity <= 0) return false;
        String sql = """
            UPDATE inventory
            SET available_quantity = available_quantity + ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE variant_id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setLong(2, variantId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Order> findOrdersByUserId(Long userId) {
        List<Order> orders = new ArrayList<>();
        if (userId == null) {
            return orders;
        }

        String sql = """
            SELECT id, order_number, user_id, coupon_id, subtotal, discount_amount,
                   shipping_amount, tax_amount, total_amount, order_status, payment_status,
                   created_at, updated_at
            FROM orders
            WHERE user_id = ?
            ORDER BY created_at DESC, id DESC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrder(rs);
                    orders.add(order);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Populate items for each order in customer list
        for (Order order : orders) {
            order.setItems(findOrderItemsWithDetails(order.getId()));
        }

        return orders;
    }

    @Override
    public Order findOrderByOrderNumber(String orderNumber, Long userId) {
        if (orderNumber == null || userId == null) {
            return null;
        }

        String sql = """
            SELECT id, order_number, user_id, coupon_id, subtotal, discount_amount,
                   shipping_amount, tax_amount, total_amount, order_status, payment_status,
                   created_at, updated_at
            FROM orders
            WHERE order_number = ? AND user_id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, orderNumber.trim());
            ps.setLong(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public Order findOrderById(Long orderId, Long userId) {
        if (orderId == null || userId == null) {
            return null;
        }

        String sql = """
            SELECT id, order_number, user_id, coupon_id, subtotal, discount_amount,
                   shipping_amount, tax_amount, total_amount, order_status, payment_status,
                   created_at, updated_at
            FROM orders
            WHERE id = ? AND user_id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, orderId);
            ps.setLong(2, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<OrderItem> findOrderItemsWithDetails(Long orderId) {
        List<OrderItem> list = new ArrayList<>();
        if (orderId == null) {
            return list;
        }

        String sql = """
            SELECT oi.id, oi.order_id, oi.variant_id, oi.product_name, oi.sku,
                   oi.quantity, oi.unit_price, oi.discount_amount, oi.total_price, oi.created_at,
                   pv.size, pv.color, b.name AS brand_name, pi.image_url
            FROM order_items oi
            LEFT JOIN product_variants pv ON oi.variant_id = pv.id
            LEFT JOIN products p ON pv.product_id = p.id
            LEFT JOIN brands b ON p.brand_id = b.id
            LEFT JOIN (
                SELECT product_id, image_url,
                       ROW_NUMBER() OVER(PARTITION BY product_id ORDER BY is_primary DESC, display_order ASC, id ASC) AS rn
                FROM product_images
            ) pi ON p.id = pi.product_id AND pi.rn = 1
            WHERE oi.order_id = ?
            ORDER BY oi.id ASC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getLong("id"));
                    item.setOrderId(rs.getLong("order_id"));
                    item.setVariantId(rs.getLong("variant_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setSku(rs.getString("sku"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setDiscountAmount(rs.getBigDecimal("discount_amount"));
                    item.setTotalPrice(rs.getBigDecimal("total_price"));
                    Timestamp ca = rs.getTimestamp("created_at");
                    if (ca != null) item.setCreatedAt(ca.toLocalDateTime());

                    item.setSize(rs.getString("size"));
                    item.setColor(rs.getString("color"));
                    item.setBrandName(rs.getString("brand_name"));
                    item.setImageUrl(rs.getString("image_url"));

                    list.add(item);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public OrderAddress findOrderAddress(Long orderId) {
        if (orderId == null) {
            return null;
        }

        String sql = """
            SELECT id, order_id, full_name, phone, address_line1, address_line2,
                   city, state, pincode, country, address_type
            FROM order_addresses
            WHERE order_id = ?
            LIMIT 1
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    OrderAddress oa = new OrderAddress();
                    oa.setId(rs.getLong("id"));
                    oa.setOrderId(rs.getLong("order_id"));
                    oa.setFullName(rs.getString("full_name"));
                    oa.setPhone(rs.getString("phone"));
                    oa.setAddressLine1(rs.getString("address_line1"));
                    oa.setAddressLine2(rs.getString("address_line2"));
                    oa.setCity(rs.getString("city"));
                    oa.setState(rs.getString("state"));
                    oa.setPincode(rs.getString("pincode"));
                    oa.setCountry(rs.getString("country"));
                    oa.setAddressType(rs.getString("address_type"));
                    return oa;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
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
}
