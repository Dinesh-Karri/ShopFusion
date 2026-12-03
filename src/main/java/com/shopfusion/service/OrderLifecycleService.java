package com.shopfusion.service;

import com.shopfusion.model.Order;

/**
 * Service managing order lifecycle transitions, customer cancellation,
 * inventory restoration, and refund foundation.
 */
public interface OrderLifecycleService {

    /**
     * Cancels an order requested by an authenticated customer.
     * Enforces ownership, cancellation eligibility, inventory release,
     * and refund initiation if already paid.
     *
     * @param userId  Authenticated customer ID
     * @param orderId Local order ID
     * @param reason  Optional customer cancellation reason
     * @return OrderCancellationResult outcome
     */
    OrderCancellationResult cancelOrder(Long userId, Long orderId, String reason);

    /**
     * Validates whether an order can transition from currentStatus to targetStatus.
     *
     * @param currentStatus Current status
     * @param targetStatus  Desired target status
     * @return true if valid
     */
    boolean isValidTransition(String currentStatus, String targetStatus);

    /**
     * Loads order details with ownership verification.
     */
    Order findOrderById(Long orderId, Long userId);
}
