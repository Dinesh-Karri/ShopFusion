package com.shopfusion.service.impl;

import com.shopfusion.dao.OrderDAO;
import com.shopfusion.dao.PaymentDAO;
import com.shopfusion.dao.RefundDAO;
import com.shopfusion.dao.impl.OrderDAOImpl;
import com.shopfusion.dao.impl.PaymentDAOImpl;
import com.shopfusion.dao.impl.RefundDAOImpl;
import com.shopfusion.model.Order;
import com.shopfusion.model.OrderItem;
import com.shopfusion.model.Payment;
import com.shopfusion.model.Refund;
import com.shopfusion.service.OrderCancellationResult;
import com.shopfusion.service.OrderLifecycleService;
import com.shopfusion.util.DBConnection;
import com.shopfusion.util.OrderStatusTransition;
import com.shopfusion.util.RazorpayClient;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderLifecycleServiceImpl implements OrderLifecycleService {

    private static final Logger LOGGER = Logger.getLogger(OrderLifecycleServiceImpl.class.getName());

    private final OrderDAO orderDAO;
    private final PaymentDAO paymentDAO;
    private final RefundDAO refundDAO;
    private final RazorpayClient razorpayClient;

    public OrderLifecycleServiceImpl() {
        this(new OrderDAOImpl(), new PaymentDAOImpl(), new RefundDAOImpl(), new RazorpayClient());
    }

    public OrderLifecycleServiceImpl(OrderDAO orderDAO, PaymentDAO paymentDAO, RefundDAO refundDAO, RazorpayClient razorpayClient) {
        this.orderDAO = orderDAO;
        this.paymentDAO = paymentDAO;
        this.refundDAO = refundDAO;
        this.razorpayClient = razorpayClient;
    }

    @Override
    public OrderCancellationResult cancelOrder(Long userId, Long orderId, String reason) {
        // Step 1: Input parameter validation
        if (userId == null || userId <= 0) {
            return OrderCancellationResult.failure("Authentication required to cancel order.");
        }
        if (orderId == null || orderId <= 0) {
            return OrderCancellationResult.failure("Invalid order identifier.");
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // Step 2: Lock order row & verify ownership
            Order order = orderDAO.findOrderByIdForUpdate(conn, orderId, userId);
            if (order == null) {
                conn.rollback();
                return OrderCancellationResult.failure("Order not found or does not belong to your account.");
            }

            String currentStatus = order.getOrderStatus();

            // Step 3: Idempotency check: Already cancelled
            if (OrderStatusTransition.STATUS_CANCELLED.equalsIgnoreCase(currentStatus)) {
                conn.rollback();
                return OrderCancellationResult.success(
                        order.getOrderNumber(),
                        orderId,
                        currentStatus,
                        true,
                        false,
                        null,
                        "This order has already been cancelled."
                );
            }

            // Step 4: Validate cancellation eligibility
            if (!OrderStatusTransition.isCancellable(currentStatus)) {
                conn.rollback();
                if (OrderStatusTransition.STATUS_SHIPPED.equalsIgnoreCase(currentStatus)) {
                    return OrderCancellationResult.failure(
                            "Orders that have already shipped cannot be cancelled. You may request a return after delivery."
                    );
                } else if (OrderStatusTransition.STATUS_DELIVERED.equalsIgnoreCase(currentStatus)) {
                    return OrderCancellationResult.failure(
                            "Delivered orders cannot be cancelled. Please use the return request option."
                    );
                } else {
                    return OrderCancellationResult.failure(
                            "Order cannot be cancelled in its current status (" + currentStatus + ")."
                    );
                }
            }

            // Step 5: Restore Inventory (Deducted at checkout placement)
            List<OrderItem> items = orderDAO.findOrderItemsByOrderId(conn, orderId);
            if (items != null && !items.isEmpty()) {
                for (OrderItem item : items) {
                    if (item.getVariantId() != null && item.getQuantity() != null && item.getQuantity() > 0) {
                        // Lock inventory row
                        orderDAO.lockAndGetAvailableStock(conn, item.getVariantId());

                        // Add stock back to available quantity
                        boolean restored = orderDAO.restoreInventory(conn, item.getVariantId(), item.getQuantity());
                        if (!restored) {
                            conn.rollback();
                            LOGGER.severe("Failed to restore inventory for variant ID: " + item.getVariantId());
                            return OrderCancellationResult.failure("Failed to release inventory during order cancellation.");
                        }

                        // Record RELEASE inventory movement audit
                        boolean movementLogged = orderDAO.recordInventoryMovement(
                                conn,
                                item.getVariantId(),
                                "RELEASE",
                                item.getQuantity(),
                                "ORDER",
                                orderId,
                                "Order cancellation #" + order.getOrderNumber()
                        );
                        if (!movementLogged) {
                            conn.rollback();
                            LOGGER.severe("Failed to record RELEASE movement for variant ID: " + item.getVariantId());
                            return OrderCancellationResult.failure("Failed to log inventory movement during cancellation.");
                        }
                    }
                }
            }

            // Step 6: Transition Order Status to CANCELLED
            boolean orderUpdated = orderDAO.updateOrderStatus(conn, orderId, OrderStatusTransition.STATUS_CANCELLED);
            if (!orderUpdated) {
                conn.rollback();
                return OrderCancellationResult.failure("Failed to update order status to CANCELLED.");
            }

            // Step 7: Payment & Refund Handling
            boolean refundInitiated = false;
            Long refundId = null;

            if (OrderStatusTransition.PAYMENT_PAID.equalsIgnoreCase(order.getPaymentStatus())) {
                // Paid Order: Requires Refund Initiation
                Payment payment = paymentDAO.findPaymentByOrderId(conn, orderId);
                Long paymentId = (payment != null) ? payment.getId() : null;

                // Idempotency check on refunds: ensure no duplicate refund
                Refund existingRefund = refundDAO.findRefundByOrderId(conn, orderId);
                if (existingRefund != null) {
                    refundInitiated = true;
                    refundId = existingRefund.getId();
                } else if (paymentId != null) {
                    String cleanReason = (reason != null && !reason.isBlank())
                            ? reason.trim()
                            : "Customer requested cancellation";
                    if (cleanReason.length() > 500) {
                        cleanReason = cleanReason.substring(0, 500);
                    }

                    Refund newRefund = new Refund(
                            paymentId,
                            orderId,
                            order.getTotalAmount(),
                            cleanReason,
                            Refund.STATUS_PENDING
                    );
                    refundId = refundDAO.createRefund(conn, newRefund);
                    if (refundId != null) {
                        refundInitiated = true;
                    }
                }
            }

            // Step 8: Commit the atomic single-connection transaction
            conn.commit();
            LOGGER.info("Order ID: " + orderId + " (" + order.getOrderNumber() + ") cancelled successfully by user ID: " + userId);

            String message = refundInitiated
                    ? "Order has been cancelled successfully. Your refund of ₹" + order.getFormattedTotalAmount() + " has been initiated."
                    : "Order has been cancelled successfully.";

            return OrderCancellationResult.success(
                    order.getOrderNumber(),
                    orderId,
                    currentStatus,
                    false,
                    refundInitiated,
                    refundId,
                    message
            );

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            LOGGER.log(Level.SEVERE, "Error cancelling order ID: " + orderId, e);
            return OrderCancellationResult.failure("A database error occurred while cancelling your order. No changes were made.");
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }

    @Override
    public boolean isValidTransition(String currentStatus, String targetStatus) {
        return OrderStatusTransition.isValidTransition(currentStatus, targetStatus);
    }

    @Override
    public Order findOrderById(Long orderId, Long userId) {
        if (orderId == null || userId == null) return null;
        Order order = orderDAO.findOrderById(orderId, userId);
        if (order != null) {
            order.setItems(orderDAO.findOrderItemsWithDetails(orderId));
            order.setShippingAddress(orderDAO.findOrderAddress(orderId));
        }
        return order;
    }
}
