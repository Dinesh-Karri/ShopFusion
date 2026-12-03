package com.shopfusion.dao;

import com.shopfusion.model.Order;
import com.shopfusion.model.OrderAddress;
import com.shopfusion.model.OrderItem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface OrderDAO {

    // Transactional operations

    Long createOrder(Connection conn, Order order) throws SQLException;

    boolean createOrderItem(Connection conn, OrderItem item) throws SQLException;

    boolean createOrderAddress(Connection conn, OrderAddress address) throws SQLException;

    int lockAndGetAvailableStock(Connection conn, Long variantId) throws SQLException;

    boolean deductInventory(Connection conn, Long variantId, int quantity) throws SQLException;

    boolean recordInventoryMovement(Connection conn, Long variantId, String movementType,
                                    int quantity, String refType, Long refId, String notes) throws SQLException;

    boolean markCartOrdered(Connection conn, Long cartId) throws SQLException;

    boolean orderNumberExists(Connection conn, String orderNumber) throws SQLException;

    boolean updatePaymentAndOrderStatus(Connection conn, Long orderId, String paymentStatus, String orderStatus) throws SQLException;

    boolean updateOrderStatus(Connection conn, Long orderId, String orderStatus) throws SQLException;

    Order findOrderByIdForUpdate(Connection conn, Long orderId, Long userId) throws SQLException;

    Order findOrderById(Connection conn, Long orderId, Long userId) throws SQLException;

    List<OrderItem> findOrderItemsByOrderId(Connection conn, Long orderId) throws SQLException;

    boolean restoreInventory(Connection conn, Long variantId, int quantity) throws SQLException;

    // Read queries

    List<Order> findOrdersByUserId(Long userId);

    Order findOrderByOrderNumber(String orderNumber, Long userId);

    Order findOrderById(Long orderId, Long userId);

    List<OrderItem> findOrderItemsWithDetails(Long orderId);

    OrderAddress findOrderAddress(Long orderId);
}
