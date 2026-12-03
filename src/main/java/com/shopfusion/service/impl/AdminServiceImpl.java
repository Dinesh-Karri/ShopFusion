package com.shopfusion.service.impl;

import com.shopfusion.dao.AdminActivityLogDAO;
import com.shopfusion.dao.AdminDAO;
import com.shopfusion.dao.impl.AdminActivityLogDAOImpl;
import com.shopfusion.dao.impl.AdminDAOImpl;
import com.shopfusion.model.AdminActivityLog;
import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Order;
import com.shopfusion.model.Product;
import com.shopfusion.service.AdminService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AdminServiceImpl implements AdminService {

    private final AdminDAO adminDAO;
    private final AdminActivityLogDAO activityLogDAO;

    public AdminServiceImpl() {
        this.adminDAO = new AdminDAOImpl();
        this.activityLogDAO = new AdminActivityLogDAOImpl();
    }

    public AdminServiceImpl(AdminDAO adminDAO, AdminActivityLogDAO activityLogDAO) {
        this.adminDAO = adminDAO;
        this.activityLogDAO = activityLogDAO;
    }

    @Override
    public Map<String, Object> getDashboardMetrics() {
        return adminDAO.getDashboardMetrics();
    }

    @Override
    public List<Order> getRecentOrders(int limit) {
        return adminDAO.getRecentOrders(limit);
    }

    @Override
    public List<AdminActivityLog> getRecentActivityLogs(int limit) {
        return activityLogDAO.getRecentLogs(limit);
    }

    @Override
    public List<Order> getAllOrders() {
        return adminDAO.getAllOrders();
    }

    @Override
    public Order getOrderDetails(Long orderId) {
        return adminDAO.getOrderById(orderId);
    }

    @Override
    public boolean isValidOrderStatusTransition(String currentStatus, String targetStatus) {
        if (currentStatus == null || targetStatus == null) return false;
        String curr = currentStatus.trim().toUpperCase();
        String tgt = targetStatus.trim().toUpperCase();
        if (curr.equals(tgt)) return false;

        return switch (curr) {
            case "PLACED" -> "CONFIRMED".equals(tgt) || "CANCELLED".equals(tgt);
            case "CONFIRMED" -> "PROCESSING".equals(tgt) || "CANCELLED".equals(tgt);
            case "PROCESSING" -> "SHIPPED".equals(tgt) || "CANCELLED".equals(tgt);
            case "SHIPPED" -> "DELIVERED".equals(tgt);
            case "DELIVERED", "CANCELLED" -> false;
            default -> false;
        };
    }

    @Override
    public boolean updateOrderStatus(Long orderId, String targetStatus, Long adminId, String clientIp) {
        if (orderId == null || targetStatus == null || targetStatus.isBlank()) return false;
        Order order = adminDAO.getOrderById(orderId);
        if (order == null) return false;

        String currentStatus = order.getOrderStatus();
        if (!isValidOrderStatusTransition(currentStatus, targetStatus)) {
            return false;
        }

        boolean updated = adminDAO.updateOrderStatus(orderId, targetStatus.trim().toUpperCase());
        if (updated) {
            activityLogDAO.logActivity(
                    adminId,
                    "ORDER_STATUS_UPDATE",
                    "ORDER",
                    orderId,
                    "Updated order #" + order.getOrderNumber() + " status from " + currentStatus + " to " + targetStatus,
                    clientIp
            );
        }
        return updated;
    }

    @Override
    public List<Product> getAllProducts() {
        return adminDAO.getAllAdminProducts();
    }

    @Override
    public boolean createProduct(Product product, Long adminId, String clientIp) {
        if (product == null || product.getName() == null || product.getName().isBlank()) return false;
        boolean created = adminDAO.createProduct(product);
        if (created) {
            activityLogDAO.logActivity(
                    adminId,
                    "PRODUCT_CREATE",
                    "PRODUCT",
                    product.getId(),
                    "Created product: " + product.getName(),
                    clientIp
            );
        }
        return created;
    }

    @Override
    public boolean updateProductStatus(Long productId, String status, Long adminId, String clientIp) {
        if (productId == null || status == null || status.isBlank()) return false;
        String newStatus = status.trim().toUpperCase();
        if (!"ACTIVE".equals(newStatus) && !"INACTIVE".equals(newStatus)) return false;

        boolean updated = adminDAO.updateProductStatus(productId, newStatus);
        if (updated) {
            activityLogDAO.logActivity(
                    adminId,
                    "PRODUCT_STATUS_UPDATE",
                    "PRODUCT",
                    productId,
                    "Updated product " + productId + " status to " + newStatus,
                    clientIp
            );
        }
        return updated;
    }

    @Override
    public boolean updateProductPrices(Long productId, BigDecimal basePrice, BigDecimal discountPrice, Long adminId, String clientIp) {
        if (productId == null || basePrice == null || basePrice.compareTo(BigDecimal.ZERO) <= 0) return false;
        if (discountPrice != null && discountPrice.compareTo(basePrice) >= 0) {
            return false;
        }

        boolean updated = adminDAO.updateProductPrices(productId, basePrice, discountPrice);
        if (updated) {
            activityLogDAO.logActivity(
                    adminId,
                    "PRODUCT_PRICE_UPDATE",
                    "PRODUCT",
                    productId,
                    "Updated product " + productId + " base price=" + basePrice + ", discount price=" + discountPrice,
                    clientIp
            );
        }
        return updated;
    }

    @Override
    public List<Category> getAllCategories() {
        return adminDAO.getAllAdminCategories();
    }

    @Override
    public boolean updateCategoryStatus(Long categoryId, String status, Long adminId, String clientIp) {
        if (categoryId == null || status == null || status.isBlank()) return false;
        String newStatus = status.trim().toUpperCase();
        if (!"ACTIVE".equals(newStatus) && !"INACTIVE".equals(newStatus)) return false;

        boolean updated = adminDAO.updateCategoryStatus(categoryId, newStatus);
        if (updated) {
            activityLogDAO.logActivity(
                    adminId,
                    "CATEGORY_STATUS_UPDATE",
                    "CATEGORY",
                    categoryId,
                    "Updated category " + categoryId + " status to " + newStatus,
                    clientIp
            );
        }
        return updated;
    }

    @Override
    public List<Brand> getAllBrands() {
        return adminDAO.getAllAdminBrands();
    }

    @Override
    public boolean updateBrandStatus(Long brandId, String status, Long adminId, String clientIp) {
        if (brandId == null || status == null || status.isBlank()) return false;
        String newStatus = status.trim().toUpperCase();
        if (!"ACTIVE".equals(newStatus) && !"INACTIVE".equals(newStatus)) return false;

        boolean updated = adminDAO.updateBrandStatus(brandId, newStatus);
        if (updated) {
            activityLogDAO.logActivity(
                    adminId,
                    "BRAND_STATUS_UPDATE",
                    "BRAND",
                    brandId,
                    "Updated brand " + brandId + " status to " + newStatus,
                    clientIp
            );
        }
        return updated;
    }

    @Override
    public List<Map<String, Object>> getInventoryList() {
        return adminDAO.getInventoryList();
    }

    @Override
    public boolean adjustInventory(Long variantId, int newQuantity, String movementType, String notes, Long adminId, String clientIp) {
        if (variantId == null || newQuantity < 0) return false;
        String mType = (movementType != null && !movementType.isBlank()) ? movementType.trim().toUpperCase() : "ADJUSTMENT";

        boolean adjusted = adminDAO.adjustInventory(variantId, newQuantity, mType, notes, adminId);
        if (adjusted) {
            activityLogDAO.logActivity(
                    adminId,
                    "INVENTORY_ADJUST",
                    "PRODUCT_VARIANT",
                    variantId,
                    "Adjusted stock for variant " + variantId + " to " + newQuantity + " (" + mType + ")",
                    clientIp
            );
        }
        return adjusted;
    }
}
