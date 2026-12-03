package com.shopfusion.service;

import com.shopfusion.model.AdminActivityLog;
import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Order;
import com.shopfusion.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface AdminService {

    Map<String, Object> getDashboardMetrics();

    List<Order> getRecentOrders(int limit);

    List<AdminActivityLog> getRecentActivityLogs(int limit);

    List<Order> getAllOrders();

    Order getOrderDetails(Long orderId);

    boolean updateOrderStatus(Long orderId, String targetStatus, Long adminId, String clientIp);

    boolean isValidOrderStatusTransition(String currentStatus, String targetStatus);

    List<Product> getAllProducts();

    boolean createProduct(Product product, Long adminId, String clientIp);

    boolean updateProductStatus(Long productId, String status, Long adminId, String clientIp);

    boolean updateProductPrices(Long productId, BigDecimal basePrice, BigDecimal discountPrice, Long adminId, String clientIp);

    List<Category> getAllCategories();

    boolean updateCategoryStatus(Long categoryId, String status, Long adminId, String clientIp);

    List<Brand> getAllBrands();

    boolean updateBrandStatus(Long brandId, String status, Long adminId, String clientIp);

    List<Map<String, Object>> getInventoryList();

    boolean adjustInventory(Long variantId, int newQuantity, String movementType, String notes, Long adminId, String clientIp);
}
