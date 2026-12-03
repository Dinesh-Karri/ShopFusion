package com.shopfusion.dao;

import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Order;
import com.shopfusion.model.Product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for administrative management and dashboard operations.
 */
public interface AdminDAO {

    /**
     * Aggregates real-time dashboard KPIs.
     */
    Map<String, Object> getDashboardMetrics();

    /**
     * Retrieves recent orders.
     */
    List<Order> getRecentOrders(int limit);

    /**
     * Retrieves all orders with customer details.
     */
    List<Order> getAllOrders();

    /**
     * Retrieves comprehensive order details by ID for administrative review.
     */
    Order getOrderById(Long orderId);

    /**
     * Updates an order status with state persistence.
     */
    boolean updateOrderStatus(Long orderId, String newStatus);

    /**
     * Retrieves all products with metadata for admin management.
     */
    List<Product> getAllAdminProducts();

    /**
     * Updates product active/inactive status.
     */
    boolean updateProductStatus(Long productId, String newStatus);

    /**
     * Creates a new product in the catalog.
     */
    boolean createProduct(Product product);

    /**
     * Updates product pricing.
     */
    boolean updateProductPrices(Long productId, BigDecimal basePrice, BigDecimal discountPrice);

    /**
     * Retrieves all categories for admin management.
     */
    List<Category> getAllAdminCategories();

    /**
     * Updates category status.
     */
    boolean updateCategoryStatus(Long categoryId, String newStatus);

    /**
     * Retrieves all brands for admin management.
     */
    List<Brand> getAllAdminBrands();

    /**
     * Updates brand status.
     */
    boolean updateBrandStatus(Long brandId, String newStatus);

    /**
     * Retrieves current inventory levels across variants.
     */
    List<Map<String, Object>> getInventoryList();

    /**
     * Adjusts inventory stock and inserts an audit movement.
     */
    boolean adjustInventory(Long variantId, int newQuantity, String movementType, String notes, Long adminId);
}
