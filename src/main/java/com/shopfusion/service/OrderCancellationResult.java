package com.shopfusion.service;

/**
 * Result DTO returned upon customer order cancellation.
 */
public class OrderCancellationResult {

    private final boolean success;
    private final String message;
    private final String orderNumber;
    private final Long orderId;
    private final String previousStatus;
    private final String newStatus;
    private final boolean alreadyCancelled;
    private final boolean refundInitiated;
    private final Long refundId;

    private OrderCancellationResult(boolean success, String message, String orderNumber,
                                    Long orderId, String previousStatus, String newStatus,
                                    boolean alreadyCancelled, boolean refundInitiated, Long refundId) {
        this.success = success;
        this.message = message;
        this.orderNumber = orderNumber;
        this.orderId = orderId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.alreadyCancelled = alreadyCancelled;
        this.refundInitiated = refundInitiated;
        this.refundId = refundId;
    }

    public static OrderCancellationResult success(String orderNumber, Long orderId,
                                                  String previousStatus, boolean alreadyCancelled,
                                                  boolean refundInitiated, Long refundId, String message) {
        return new OrderCancellationResult(true, message, orderNumber, orderId,
                previousStatus, "CANCELLED", alreadyCancelled, refundInitiated, refundId);
    }

    public static OrderCancellationResult failure(String message) {
        return new OrderCancellationResult(false, message, null, null, null, null, false, false, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getPreviousStatus() {
        return previousStatus;
    }

    public String getNewStatus() {
        return newStatus;
    }

    public boolean isAlreadyCancelled() {
        return alreadyCancelled;
    }

    public boolean isRefundInitiated() {
        return refundInitiated;
    }

    public Long getRefundId() {
        return refundId;
    }
}
