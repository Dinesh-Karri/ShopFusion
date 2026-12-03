package com.shopfusion.dao;

import com.shopfusion.model.Refund;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface RefundDAO {

    // Transaction-Aware Methods
    Long createRefund(Connection conn, Refund refund) throws SQLException;

    Refund findRefundById(Connection conn, Long id) throws SQLException;

    Refund findRefundByOrderId(Connection conn, Long orderId) throws SQLException;

    Refund findRefundByPaymentId(Connection conn, Long paymentId) throws SQLException;

    boolean updateRefundStatus(Connection conn, Long refundId, String status, String refundTransactionId) throws SQLException;

    // Standalone Methods
    Long createRefund(Refund refund);

    Refund findRefundById(Long id);

    Refund findRefundByOrderId(Long orderId);

    Refund findRefundByPaymentId(Long paymentId);

    List<Refund> findRefundsByOrderId(Long orderId);

    boolean updateRefundStatus(Long refundId, String status, String refundTransactionId);
}
