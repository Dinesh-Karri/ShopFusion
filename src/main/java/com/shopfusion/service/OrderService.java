package com.shopfusion.service;

import com.shopfusion.model.Order;

import java.util.List;

/**
 * Service managing customer order retrieval, details with full snapshots,
 * and business eligibility rules (cancellation, payment retry).
 */
public interface OrderService {

    /**
     * Retrieves all orders for the authenticated customer, sorted newest first.
     * Enforces ownership filter: order.user_id = authenticatedUser.id.
     *
     * @param userId Authenticated customer ID
     * @return List of customer orders with item previews
     */
    List<Order> getCustomerOrders(Long userId);

    /**
     * Retrieves comprehensive order details including item snapshots and shipping address.
     * Enforces ownership strictly: returns null if the order belongs to another user.
     *
     * @param orderId Local order ID
     * @param userId  Authenticated customer ID
     * @return Order with items and address snapshot, or null
     */
    Order getCustomerOrderDetails(Long orderId, Long userId);

    /**
     * Checks if the order is eligible for cancellation by the customer.
     * Authoritative backend policy: only PLACED or CONFIRMED orders can be cancelled.
     */
    boolean isCancellable(Order order);

    /**
     * Checks if the order is eligible for payment retry.
     * An order is payable only if status is PLACED and payment is PENDING.
     */
    boolean isPayable(Order order);

    /**
     * Cancels an order requested by the customer.
     */
    OrderCancellationResult cancelOrder(Long userId, Long orderId, String reason);
}
