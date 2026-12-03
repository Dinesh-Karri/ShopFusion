package com.shopfusion.dao.impl;

import com.shopfusion.dao.AdminDAO;
import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Order;
import com.shopfusion.model.OrderAddress;
import com.shopfusion.model.OrderItem;
import com.shopfusion.model.Product;
import com.shopfusion.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdminDAOImpl implements AdminDAO {

    private static final Logger LOGGER = Logger.getLogger(AdminDAOImpl.class.getName());

    @Override
    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalRevenue", BigDecimal.ZERO);
        metrics.put("totalOrders", 0L);
        metrics.put("totalProducts", 0L);
        metrics.put("outOfStockCount", 0L);
        metrics.put("pendingReviewsCount", 0L);
        metrics.put("totalUsersCount", 0L);

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. Total revenue & orders
            try (ResultSet rs = stmt.executeQuery("""
                SELECT 
                    COUNT(*) AS total_orders,
                    COALESCE(SUM(CASE WHEN order_status NOT IN ('CANCELLED', 'FAILED') THEN total_amount ELSE 0 END), 0) AS total_revenue
                FROM orders
                """)) {
                if (rs.next()) {
                    metrics.put("totalOrders", rs.getLong("total_orders"));
                    metrics.put("totalRevenue", rs.getBigDecimal("total_revenue"));
                }
            }

            // 2. Total products
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total_products FROM products")) {
                if (rs.next()) {
                    metrics.put("totalProducts", rs.getLong("total_products"));
                }
            }

            // 3. Out of stock products
            try (ResultSet rs = stmt.executeQuery("""
                SELECT COUNT(DISTINCT p.id) AS out_of_stock
                FROM products p
                LEFT JOIN (
                    SELECT pv.product_id, SUM(COALESCE(inv.available_quantity, 0)) AS total_stock
                    FROM product_variants pv
                    LEFT JOIN inventory inv ON pv.id = inv.variant_id
                    WHERE pv.status = 'ACTIVE'
                    GROUP BY pv.product_id
                ) s ON p.id = s.product_id
                WHERE COALESCE(s.total_stock, 0) = 0
                """)) {
                if (rs.next()) {
                    metrics.put("outOfStockCount", rs.getLong("out_of_stock"));
                }
            }

            // 4. Pending reviews
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS pending_reviews FROM product_reviews WHERE status = 'PENDING'")) {
                if (rs.next()) {
                    metrics.put("pendingReviewsCount", rs.getLong("pending_reviews"));
                }
            }

            // 5. Total registered users
            try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total_users FROM users")) {
                if (rs.next()) {
                    metrics.put("totalUsersCount", rs.getLong("total_users"));
                }
            }

        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load dashboard metrics", e);
        }

        return metrics;
    }

    @Override
    public List<Order> getRecentOrders(int limit) {
        int boundedLimit = (limit <= 0) ? 5 : Math.min(limit, 50);
        String sql = """
            SELECT id, order_number, user_id, coupon_id, subtotal, discount_amount,
                   shipping_amount, tax_amount, total_amount, order_status,
                   payment_status, created_at, updated_at
            FROM orders
            ORDER BY created_at DESC, id DESC
            LIMIT ?
            """;
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boundedLimit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch recent orders", e);
        }
        return orders;
    }

    @Override
    public List<Order> getAllOrders() {
        String sql = """
            SELECT id, order_number, user_id, coupon_id, subtotal, discount_amount,
                   shipping_amount, tax_amount, total_amount, order_status,
                   payment_status, created_at, updated_at
            FROM orders
            ORDER BY created_at DESC, id DESC
            """;
        List<Order> orders = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch all orders", e);
        }
        return orders;
    }

    @Override
    public Order getOrderById(Long orderId) {
        if (orderId == null || orderId <= 0) return null;
        String sql = """
            SELECT id, order_number, user_id, coupon_id, subtotal, discount_amount,
                   shipping_amount, tax_amount, total_amount, order_status,
                   payment_status, created_at, updated_at
            FROM orders
            WHERE id = ?
            """;
        Order order = null;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    order = mapOrder(rs);
                }
            }
            if (order != null) {
                order.setItems(getOrderItems(conn, orderId));
                order.setShippingAddress(getOrderShippingAddress(conn, orderId));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to fetch order details for id=" + orderId, e);
        }
        return order;
    }

    @Override
    public boolean updateOrderStatus(Long orderId, String newStatus) {
        if (orderId == null || newStatus == null || newStatus.isBlank()) return false;
        String sql = "UPDATE orders SET order_status = ?, updated_at = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.trim());
            ps.setLong(2, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update order status", e);
            return false;
        }
    }

    @Override
    public List<Product> getAllAdminProducts() {
        List<Product> products = new ArrayList<>();
        String sql = """
            SELECT p.id, p.brand_id, p.category_id, p.name, p.slug, p.short_description,
                   p.description, p.base_price, p.discount_price, p.gender, p.material,
                   p.care_instructions, p.status, p.created_at, p.updated_at,
                   b.name AS brand_name, c.name AS category_name,
                   (
                       SELECT pi.image_url
                       FROM product_images pi
                       WHERE pi.product_id = p.id AND pi.is_primary = 1
                       LIMIT 1
                   ) AS image_url
            FROM products p
            LEFT JOIN brands b ON p.brand_id = b.id
            LEFT JOIN categories c ON p.category_id = c.id
            ORDER BY p.id ASC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = new Product();
                p.setId(rs.getLong("id"));
                p.setBrandId(rs.getLong("brand_id"));
                p.setCategoryId(rs.getLong("category_id"));
                p.setName(rs.getString("name"));
                p.setSlug(rs.getString("slug"));
                p.setShortDescription(rs.getString("short_description"));
                p.setDescription(rs.getString("description"));
                p.setBasePrice(rs.getBigDecimal("base_price"));
                p.setDiscountPrice(rs.getBigDecimal("discount_price"));
                p.setGender(rs.getString("gender"));
                p.setMaterial(rs.getString("material"));
                p.setStatus(rs.getString("status"));
                p.setBrandName(rs.getString("brand_name"));
                p.setCategoryName(rs.getString("category_name"));
                p.setImageUrl(rs.getString("image_url"));
                Timestamp ts = rs.getTimestamp("created_at");
                if (ts != null) p.setCreatedAt(ts.toLocalDateTime());
                products.add(p);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load admin products", e);
        }
        return products;
    }

    @Override
    public boolean updateProductStatus(Long productId, String newStatus) {
        if (productId == null || newStatus == null || newStatus.isBlank()) return false;
        String sql = "UPDATE products SET status = ?, updated_at = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.trim().toUpperCase());
            ps.setLong(2, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update product status", e);
            return false;
        }
    }

    @Override
    public boolean createProduct(Product product) {
        if (product == null) return false;
        String sql = """
            INSERT INTO products (brand_id, category_id, name, slug, short_description, description, base_price, discount_price, gender, material, status, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setObject(1, product.getBrandId());
            ps.setObject(2, product.getCategoryId());
            ps.setString(3, product.getName());
            String slug = product.getSlug();
            if (slug == null || slug.isBlank()) {
                slug = product.getName().toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "") + "-" + System.currentTimeMillis();
            }
            ps.setString(4, slug);
            ps.setString(5, product.getShortDescription() != null ? product.getShortDescription() : product.getName());
            ps.setString(6, product.getDescription() != null ? product.getDescription() : product.getName());
            ps.setBigDecimal(7, product.getBasePrice());
            ps.setBigDecimal(8, product.getDiscountPrice());
            ps.setString(9, product.getGender() != null ? product.getGender() : "UNISEX");
            ps.setString(10, product.getMaterial() != null ? product.getMaterial() : "Cotton");
            ps.setString(11, product.getStatus() != null ? product.getStatus() : "ACTIVE");

            int affected = ps.executeUpdate();
            if (affected > 0 && product.getImageUrl() != null && !product.getImageUrl().isBlank()) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        long newId = rs.getLong(1);
                        String imgSql = "INSERT INTO product_images (product_id, image_url, is_primary) VALUES (?, ?, 1)";
                        try (PreparedStatement imgPs = conn.prepareStatement(imgSql)) {
                            imgPs.setLong(1, newId);
                            imgPs.setString(2, product.getImageUrl());
                            imgPs.executeUpdate();
                        }
                    }
                }
            }
            return affected > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to create product", e);
            return false;
        }
    }

    @Override
    public boolean updateProductPrices(Long productId, BigDecimal basePrice, BigDecimal discountPrice) {
        if (productId == null || basePrice == null || basePrice.compareTo(BigDecimal.ZERO) < 0) return false;
        String sql = "UPDATE products SET base_price = ?, discount_price = ?, updated_at = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, basePrice);
            if (discountPrice != null && discountPrice.compareTo(BigDecimal.ZERO) > 0) {
                ps.setBigDecimal(2, discountPrice);
            } else {
                ps.setNull(2, Types.DECIMAL);
            }
            ps.setLong(3, productId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update product prices", e);
            return false;
        }
    }

    @Override
    public List<Category> getAllAdminCategories() {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT id, name, slug, parent_id, description, image_url, status, created_at, updated_at FROM categories ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getLong("id"));
                c.setName(rs.getString("name"));
                c.setSlug(rs.getString("slug"));
                long pid = rs.getLong("parent_id");
                if (!rs.wasNull()) c.setParentId(pid);
                c.setDescription(rs.getString("description"));
                c.setImageUrl(rs.getString("image_url"));
                c.setStatus(rs.getString("status"));
                list.add(c);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load admin categories", e);
        }
        return list;
    }

    @Override
    public boolean updateCategoryStatus(Long categoryId, String newStatus) {
        if (categoryId == null || newStatus == null) return false;
        String sql = "UPDATE categories SET status = ?, updated_at = NOW() WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.trim().toUpperCase());
            ps.setLong(2, categoryId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update category status", e);
            return false;
        }
    }

    @Override
    public List<Brand> getAllAdminBrands() {
        List<Brand> list = new ArrayList<>();
        String sql = "SELECT id, name, description, logo_url, status, created_at FROM brands ORDER BY id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Brand b = new Brand();
                b.setId(rs.getLong("id"));
                b.setName(rs.getString("name"));
                b.setDescription(rs.getString("description"));
                b.setLogoUrl(rs.getString("logo_url"));
                b.setStatus(rs.getString("status"));
                list.add(b);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load admin brands", e);
        }
        return list;
    }

    @Override
    public boolean updateBrandStatus(Long brandId, String newStatus) {
        if (brandId == null || newStatus == null) return false;
        String sql = "UPDATE brands SET status = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus.trim().toUpperCase());
            ps.setLong(2, brandId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to update brand status", e);
            return false;
        }
    }

    @Override
    public List<Map<String, Object>> getInventoryList() {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = """
            SELECT pv.id AS variant_id, pv.product_id, p.name AS product_name, pv.sku, pv.size, pv.color,
                   COALESCE(inv.available_quantity, 0) AS available_quantity,
                   COALESCE(inv.reserved_quantity, 0) AS reserved_quantity,
                   COALESCE(inv.reorder_level, 5) AS reorder_level
            FROM product_variants pv
            JOIN products p ON pv.product_id = p.id
            LEFT JOIN inventory inv ON pv.id = inv.variant_id
            ORDER BY p.name ASC, pv.id ASC
            """;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> map = new HashMap<>();
                map.put("variantId", rs.getLong("variant_id"));
                map.put("productId", rs.getLong("product_id"));
                map.put("productName", rs.getString("product_name"));
                map.put("sku", rs.getString("sku"));
                map.put("size", rs.getString("size"));
                map.put("color", rs.getString("color"));
                map.put("availableQuantity", rs.getInt("available_quantity"));
                map.put("reservedQuantity", rs.getInt("reserved_quantity"));
                map.put("reorderLevel", rs.getInt("reorder_level"));
                list.add(map);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Failed to load inventory list", e);
        }
        return list;
    }

    @Override
    public boolean adjustInventory(Long variantId, int newQuantity, String movementType, String notes, Long adminId) {
        if (variantId == null || newQuantity < 0) return false;
        String mType = (movementType != null && !movementType.isBlank()) ? movementType.trim().toUpperCase() : "ADJUSTMENT";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int currentQty = 0;
                boolean exists = false;
                try (PreparedStatement checkPs = conn.prepareStatement("SELECT available_quantity FROM inventory WHERE variant_id = ? FOR UPDATE")) {
                    checkPs.setLong(1, variantId);
                    try (ResultSet rs = checkPs.executeQuery()) {
                        if (rs.next()) {
                            currentQty = rs.getInt("available_quantity");
                            exists = true;
                        }
                    }
                }

                if (exists) {
                    try (PreparedStatement updatePs = conn.prepareStatement("UPDATE inventory SET available_quantity = ?, updated_at = NOW() WHERE variant_id = ?")) {
                        updatePs.setInt(1, newQuantity);
                        updatePs.setLong(2, variantId);
                        updatePs.executeUpdate();
                    }
                } else {
                    try (PreparedStatement insertPs = conn.prepareStatement("INSERT INTO inventory (variant_id, available_quantity, reserved_quantity, reorder_level, created_at, updated_at) VALUES (?, ?, 0, 5, NOW(), NOW())")) {
                        insertPs.setLong(1, variantId);
                        insertPs.setInt(2, newQuantity);
                        insertPs.executeUpdate();
                    }
                }

                int diff = Math.abs(newQuantity - currentQty);
                if (diff == 0) diff = newQuantity;

                String movSql = """
                    INSERT INTO inventory_movements (
                        variant_id, movement_type, quantity, reference_type, reference_id, notes, created_at
                    ) VALUES (?, ?, ?, 'ADMIN_ADJUSTMENT', ?, ?, NOW())
                    """;
                try (PreparedStatement movPs = conn.prepareStatement(movSql)) {
                    movPs.setLong(1, variantId);
                    movPs.setString(2, mType);
                    movPs.setInt(3, diff);
                    if (adminId != null) {
                        movPs.setLong(4, adminId);
                    } else {
                        movPs.setNull(4, Types.BIGINT);
                    }
                    movPs.setString(5, notes != null ? notes : "Admin inventory adjustment to " + newQuantity);
                    movPs.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                LOGGER.log(Level.SEVERE, "Failed to adjust inventory in transaction", e);
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Connection error during inventory adjustment", e);
            return false;
        }
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getLong("id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setUserId(rs.getLong("user_id"));
        long couponId = rs.getLong("coupon_id");
        if (!rs.wasNull()) order.setCouponId(couponId);
        order.setSubtotal(rs.getBigDecimal("subtotal"));
        order.setDiscountAmount(rs.getBigDecimal("discount_amount"));
        order.setShippingAmount(rs.getBigDecimal("shipping_amount"));
        order.setTaxAmount(rs.getBigDecimal("tax_amount"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setOrderStatus(rs.getString("order_status"));
        order.setPaymentStatus(rs.getString("payment_status"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) order.setCreatedAt(ts.toLocalDateTime());
        Timestamp upd = rs.getTimestamp("updated_at");
        if (upd != null) order.setUpdatedAt(upd.toLocalDateTime());
        return order;
    }

    private List<OrderItem> getOrderItems(Connection conn, Long orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = """
            SELECT oi.id, oi.order_id, oi.variant_id, oi.product_name, oi.sku,
                   oi.quantity, oi.unit_price, oi.discount_amount, oi.total_price, oi.created_at,
                   pv.size, pv.color
            FROM order_items oi
            LEFT JOIN product_variants pv ON oi.variant_id = pv.id
            WHERE oi.order_id = ?
            ORDER BY oi.id ASC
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
                    item.setSize(rs.getString("size"));
                    item.setColor(rs.getString("color"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setTotalPrice(rs.getBigDecimal("total_price"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) item.setCreatedAt(ts.toLocalDateTime());
                    items.add(item);
                }
            }
        }
        return items;
    }

    private OrderAddress getOrderShippingAddress(Connection conn, Long orderId) throws SQLException {
        String sql = """
            SELECT id, order_id, full_name, phone, address_line1, address_line2,
                   city, state, pincode, country
            FROM order_addresses
            WHERE order_id = ?
            LIMIT 1
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    OrderAddress addr = new OrderAddress();
                    addr.setId(rs.getLong("id"));
                    addr.setOrderId(rs.getLong("order_id"));
                    addr.setFullName(rs.getString("full_name"));
                    addr.setPhone(rs.getString("phone"));
                    addr.setAddressLine1(rs.getString("address_line1"));
                    addr.setAddressLine2(rs.getString("address_line2"));
                    addr.setCity(rs.getString("city"));
                    addr.setState(rs.getString("state"));
                    addr.setPincode(rs.getString("pincode"));
                    addr.setCountry(rs.getString("country"));
                    return addr;
                }
            }
        }
        return null;
    }
}
