package com.shopfusion.service.impl;

import com.shopfusion.dao.OrderDAO;
import com.shopfusion.dao.impl.OrderDAOImpl;
import com.shopfusion.model.Order;
import com.shopfusion.service.OrderCancellationResult;
import com.shopfusion.service.OrderLifecycleService;
import com.shopfusion.service.OrderService;
import com.shopfusion.util.OrderStatusTransition;

import java.util.Collections;
import java.util.List;

public class OrderServiceImpl implements OrderService {

    private final OrderDAO orderDAO;
    private final OrderLifecycleService orderLifecycleService;

    public OrderServiceImpl() {
        this(new OrderDAOImpl(), new OrderLifecycleServiceImpl());
    }

    public OrderServiceImpl(OrderDAO orderDAO, OrderLifecycleService orderLifecycleService) {
        this.orderDAO = orderDAO;
        this.orderLifecycleService = orderLifecycleService;
    }

    @Override
    public List<Order> getCustomerOrders(Long userId) {
        if (userId == null || userId <= 0) {
            return Collections.emptyList();
        }
        return orderDAO.findOrdersByUserId(userId);
    }

    @Override
    public Order getCustomerOrderDetails(Long orderId, Long userId) {
        if (orderId == null || orderId <= 0 || userId == null || userId <= 0) {
            return null;
        }

        // Server-side ownership enforcement
        Order order = orderDAO.findOrderById(orderId, userId);
        if (order == null) {
            return null;
        }

        // Populate items with full snapshots
        order.setItems(orderDAO.findOrderItemsWithDetails(orderId));

        // Populate immutable address snapshot
        order.setShippingAddress(orderDAO.findOrderAddress(orderId));

        return order;
    }

    @Override
    public boolean isCancellable(Order order) {
        if (order == null || order.getOrderStatus() == null) {
            return false;
        }
        return OrderStatusTransition.isCancellable(order.getOrderStatus());
    }

    @Override
    public boolean isPayable(Order order) {
        if (order == null) {
            return false;
        }
        return OrderStatusTransition.STATUS_PLACED.equalsIgnoreCase(order.getOrderStatus())
                && OrderStatusTransition.PAYMENT_PENDING.equalsIgnoreCase(order.getPaymentStatus());
    }

    @Override
    public OrderCancellationResult cancelOrder(Long userId, Long orderId, String reason) {
        return orderLifecycleService.cancelOrder(userId, orderId, reason);
    }
}
