package com.shopfusion.dao.impl;

import com.shopfusion.dao.RefundDAO;
import com.shopfusion.model.Refund;
import com.shopfusion.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RefundDAOImpl implements RefundDAO {

    // =========================================================================
    // Transaction-Aware Implementations
    // =========================================================================

    @Override
    public Long createRefund(Connection conn, Refund refund) throws SQLException {
        if (refund == null || refund.getPaymentId() == null || refund.getOrderId() == null) {
            return null;
        }

        String sql = """
            INSERT INTO refunds (
                payment_id, order_id, amount, reason, refund_transaction_id, status
            ) VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, refund.getPaymentId());
            ps.setLong(2, refund.getOrderId());
            ps.setBigDecimal(3, refund.getAmount() != null ? refund.getAmount() : BigDecimal.ZERO);
            ps.setString(4, refund.getReason());
            ps.setString(5, refund.getRefundTransactionId());
            ps.setString(6, refund.getStatus() != null ? refund.getStatus() : Refund.STATUS_PENDING);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        refund.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public Refund findRefundById(Connection conn, Long id) throws SQLException {
        if (id == null) return null;

        String sql = """
            SELECT id, payment_id, order_id, amount, reason, refund_transaction_id,
                   status, created_at, completed_at
            FROM refunds
            WHERE id = ?
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRefund(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Refund findRefundByOrderId(Connection conn, Long orderId) throws SQLException {
        if (orderId == null) return null;

        String sql = """
            SELECT id, payment_id, order_id, amount, reason, refund_transaction_id,
                   status, created_at, completed_at
            FROM refunds
            WHERE order_id = ?
            ORDER BY id DESC
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRefund(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Refund findRefundByPaymentId(Connection conn, Long paymentId) throws SQLException {
        if (paymentId == null) return null;

        String sql = """
            SELECT id, payment_id, order_id, amount, reason, refund_transaction_id,
                   status, created_at, completed_at
            FROM refunds
            WHERE payment_id = ?
            ORDER BY id DESC
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRefund(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean updateRefundStatus(Connection conn, Long refundId, String status, String refundTransactionId)
            throws SQLException {
        if (refundId == null || status == null) return false;

        boolean isCompleted = Refund.STATUS_SUCCESS.equalsIgnoreCase(status)
                || Refund.STATUS_FAILED.equalsIgnoreCase(status);

        String sql = isCompleted
                ? """
                  UPDATE refunds
                  SET status = ?,
                      refund_transaction_id = COALESCE(?, refund_transaction_id),
                      completed_at = CURRENT_TIMESTAMP
                  WHERE id = ?
                  """
                : """
                  UPDATE refunds
                  SET status = ?,
                      refund_transaction_id = COALESCE(?, refund_transaction_id)
                  WHERE id = ?
                  """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.toUpperCase());
            ps.setString(2, refundTransactionId);
            ps.setLong(3, refundId);
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // Standalone Implementations
    // =========================================================================

    @Override
    public Long createRefund(Refund refund) {
        try (Connection conn = DBConnection.getConnection()) {
            return createRefund(conn, refund);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Refund findRefundById(Long id) {
        try (Connection conn = DBConnection.getConnection()) {
            return findRefundById(conn, id);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Refund findRefundByOrderId(Long orderId) {
        try (Connection conn = DBConnection.getConnection()) {
            return findRefundByOrderId(conn, orderId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Refund findRefundByPaymentId(Long paymentId) {
        try (Connection conn = DBConnection.getConnection()) {
            return findRefundByPaymentId(conn, paymentId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Refund> findRefundsByOrderId(Long orderId) {
        List<Refund> list = new ArrayList<>();
        if (orderId == null) return list;

        String sql = """
            SELECT id, payment_id, order_id, amount, reason, refund_transaction_id,
                   status, created_at, completed_at
            FROM refunds
            WHERE order_id = ?
            ORDER BY id ASC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRefund(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updateRefundStatus(Long refundId, String status, String refundTransactionId) {
        try (Connection conn = DBConnection.getConnection()) {
            return updateRefundStatus(conn, refundId, status, refundTransactionId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================================
    // Mapper Helper
    // =========================================================================

    private Refund mapRefund(ResultSet rs) throws SQLException {
        Refund r = new Refund();
        r.setId(rs.getLong("id"));
        r.setPaymentId(rs.getLong("payment_id"));
        r.setOrderId(rs.getLong("order_id"));
        r.setAmount(rs.getBigDecimal("amount"));
        r.setReason(rs.getString("reason"));
        r.setRefundTransactionId(rs.getString("refund_transaction_id"));
        r.setStatus(rs.getString("status"));

        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) r.setCreatedAt(ca.toLocalDateTime());

        Timestamp co = rs.getTimestamp("completed_at");
        if (co != null) r.setCompletedAt(co.toLocalDateTime());

        return r;
    }
}
