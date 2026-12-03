package com.shopfusion.dao.impl;

import com.shopfusion.dao.PaymentDAO;
import com.shopfusion.model.Payment;
import com.shopfusion.model.PaymentAttempt;
import com.shopfusion.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAOImpl implements PaymentDAO {

    // =========================================================================
    // Transaction-Aware Implementations (accept Connection conn)
    // =========================================================================

    @Override
    public Long createPayment(Connection conn, Payment payment) throws SQLException {
        if (payment == null || payment.getOrderId() == null) {
            return null;
        }

        String sql = """
            INSERT INTO payments (
                order_id, provider, payment_method, transaction_id,
                amount, currency, status
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, payment.getOrderId());
            ps.setString(2, payment.getProvider() != null ? payment.getProvider() : Payment.PROVIDER_RAZORPAY);

            String method = (payment.getPaymentMethod() != null && !payment.getPaymentMethod().isBlank())
                    ? payment.getPaymentMethod().toUpperCase()
                    : Payment.METHOD_UPI;
            ps.setString(3, method);

            ps.setString(4, payment.getTransactionId());
            ps.setBigDecimal(5, payment.getAmount() != null ? payment.getAmount() : BigDecimal.ZERO);
            ps.setString(6, payment.getCurrency() != null ? payment.getCurrency() : "INR");
            ps.setString(7, payment.getStatus() != null ? payment.getStatus() : Payment.STATUS_PENDING);

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        payment.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public Long createPaymentAttempt(Connection conn, PaymentAttempt attempt) throws SQLException {
        if (attempt == null || attempt.getPaymentId() == null) {
            return null;
        }

        String sql = """
            INSERT INTO payment_attempts (
                payment_id, provider_order_id, provider_payment_id,
                provider_signature, status, error_code, error_message
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, attempt.getPaymentId());
            ps.setString(2, attempt.getProviderOrderId());
            ps.setString(3, attempt.getProviderPaymentId());
            ps.setString(4, attempt.getProviderSignature());
            ps.setString(5, attempt.getStatus() != null ? attempt.getStatus() : PaymentAttempt.STATUS_CREATED);
            ps.setString(6, attempt.getErrorCode());
            ps.setString(7, attempt.getErrorMessage());

            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        long generatedId = rs.getLong(1);
                        attempt.setId(generatedId);
                        return generatedId;
                    }
                }
            }
        }
        return null;
    }

    @Override
    public Payment findPaymentById(Connection conn, Long paymentId) throws SQLException {
        if (paymentId == null) {
            return null;
        }

        String sql = """
            SELECT id, order_id, provider, payment_method, transaction_id,
                   amount, currency, status, paid_at, created_at, updated_at
            FROM payments
            WHERE id = ?
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPayment(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Payment findPaymentByOrderId(Connection conn, Long orderId) throws SQLException {
        if (orderId == null) {
            return null;
        }

        String sql = """
            SELECT id, order_id, provider, payment_method, transaction_id,
                   amount, currency, status, paid_at, created_at, updated_at
            FROM payments
            WHERE order_id = ?
            ORDER BY id DESC
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPayment(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Payment findPaymentByProviderOrderId(Connection conn, String providerOrderId) throws SQLException {
        if (providerOrderId == null || providerOrderId.isBlank()) {
            return null;
        }

        String sql = """
            SELECT p.id, p.order_id, p.provider, p.payment_method, p.transaction_id,
                   p.amount, p.currency, p.status, p.paid_at, p.created_at, p.updated_at
            FROM payments p
            JOIN payment_attempts pa ON p.id = pa.payment_id
            WHERE pa.provider_order_id = ?
            ORDER BY pa.id DESC
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, providerOrderId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPayment(rs);
                }
            }
        }
        return null;
    }

    @Override
    public PaymentAttempt findLatestAttemptByPaymentId(Connection conn, Long paymentId) throws SQLException {
        if (paymentId == null) {
            return null;
        }

        String sql = """
            SELECT id, payment_id, provider_order_id, provider_payment_id,
                   provider_signature, status, error_code, error_message, created_at
            FROM payment_attempts
            WHERE payment_id = ?
            ORDER BY id DESC
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPaymentAttempt(rs);
                }
            }
        }
        return null;
    }

    @Override
    public PaymentAttempt findAttemptByProviderOrderId(Connection conn, String providerOrderId) throws SQLException {
        if (providerOrderId == null || providerOrderId.isBlank()) {
            return null;
        }

        String sql = """
            SELECT id, payment_id, provider_order_id, provider_payment_id,
                   provider_signature, status, error_code, error_message, created_at
            FROM payment_attempts
            WHERE provider_order_id = ?
            ORDER BY id DESC
            LIMIT 1
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, providerOrderId.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapPaymentAttempt(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean updatePaymentSuccess(Connection conn, Long paymentId, String transactionId, String paymentMethod)
            throws SQLException {
        if (paymentId == null) {
            return false;
        }

        String sql = """
            UPDATE payments
            SET status = 'SUCCESS',
                transaction_id = COALESCE(?, transaction_id),
                payment_method = COALESCE(?, payment_method),
                paid_at = CURRENT_TIMESTAMP,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, transactionId);
            ps.setString(2, paymentMethod != null && !paymentMethod.isBlank() ? paymentMethod.toUpperCase() : null);
            ps.setLong(3, paymentId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePaymentFailure(Connection conn, Long paymentId) throws SQLException {
        if (paymentId == null) {
            return false;
        }

        String sql = """
            UPDATE payments
            SET status = 'FAILED',
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, paymentId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePaymentRefunded(Connection conn, Long paymentId) throws SQLException {
        if (paymentId == null) {
            return false;
        }

        String sql = """
            UPDATE payments
            SET status = 'REFUNDED',
                updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, paymentId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePaymentAttemptSuccess(Connection conn, Long attemptId, String providerPaymentId, String providerSignature)
            throws SQLException {
        if (attemptId == null) {
            return false;
        }

        String sql = """
            UPDATE payment_attempts
            SET status = 'SUCCESS',
                provider_payment_id = ?,
                provider_signature = ?
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, providerPaymentId);
            ps.setString(2, providerSignature);
            ps.setLong(3, attemptId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePaymentAttemptFailure(Connection conn, Long attemptId, String providerPaymentId,
                                               String providerSignature, String errorCode, String errorMessage)
            throws SQLException {
        if (attemptId == null) {
            return false;
        }

        String sql = """
            UPDATE payment_attempts
            SET status = 'FAILED',
                provider_payment_id = COALESCE(?, provider_payment_id),
                provider_signature = COALESCE(?, provider_signature),
                error_code = ?,
                error_message = ?
            WHERE id = ?
            """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, providerPaymentId);
            ps.setString(2, providerSignature);
            ps.setString(3, errorCode);
            ps.setString(4, errorMessage);
            ps.setLong(5, attemptId);
            return ps.executeUpdate() > 0;
        }
    }

    // =========================================================================
    // Standalone Implementations (manage own connection lifecycle)
    // =========================================================================

    @Override
    public Long createPayment(Payment payment) {
        try (Connection conn = DBConnection.getConnection()) {
            return createPayment(conn, payment);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Long createPaymentAttempt(PaymentAttempt attempt) {
        try (Connection conn = DBConnection.getConnection()) {
            return createPaymentAttempt(conn, attempt);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Payment findPaymentById(Long paymentId) {
        try (Connection conn = DBConnection.getConnection()) {
            return findPaymentById(conn, paymentId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Payment findPaymentByOrderId(Long orderId) {
        try (Connection conn = DBConnection.getConnection()) {
            return findPaymentByOrderId(conn, orderId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public Payment findPaymentByProviderOrderId(String providerOrderId) {
        try (Connection conn = DBConnection.getConnection()) {
            return findPaymentByProviderOrderId(conn, providerOrderId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public PaymentAttempt findLatestAttemptByPaymentId(Long paymentId) {
        try (Connection conn = DBConnection.getConnection()) {
            return findLatestAttemptByPaymentId(conn, paymentId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public PaymentAttempt findAttemptByProviderOrderId(String providerOrderId) {
        try (Connection conn = DBConnection.getConnection()) {
            return findAttemptByProviderOrderId(conn, providerOrderId);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<PaymentAttempt> findAttemptsByPaymentId(Long paymentId) {
        List<PaymentAttempt> list = new ArrayList<>();
        if (paymentId == null) {
            return list;
        }

        String sql = """
            SELECT id, payment_id, provider_order_id, provider_payment_id,
                   provider_signature, status, error_code, error_message, created_at
            FROM payment_attempts
            WHERE payment_id = ?
            ORDER BY id ASC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, paymentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPaymentAttempt(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean updatePaymentSuccess(Long paymentId, String transactionId, String paymentMethod) {
        try (Connection conn = DBConnection.getConnection()) {
            return updatePaymentSuccess(conn, paymentId, transactionId, paymentMethod);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updatePaymentFailure(Long paymentId) {
        try (Connection conn = DBConnection.getConnection()) {
            return updatePaymentFailure(conn, paymentId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updatePaymentRefunded(Long paymentId) {
        try (Connection conn = DBConnection.getConnection()) {
            return updatePaymentRefunded(conn, paymentId);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updatePaymentAttemptSuccess(Long attemptId, String providerPaymentId, String providerSignature) {
        try (Connection conn = DBConnection.getConnection()) {
            return updatePaymentAttemptSuccess(conn, attemptId, providerPaymentId, providerSignature);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean updatePaymentAttemptFailure(Long attemptId, String providerPaymentId,
                                               String providerSignature, String errorCode, String errorMessage) {
        try (Connection conn = DBConnection.getConnection()) {
            return updatePaymentAttemptFailure(conn, attemptId, providerPaymentId, providerSignature, errorCode, errorMessage);
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================================
    // ResultSet Mappers
    // =========================================================================

    private Payment mapPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getLong("id"));
        p.setOrderId(rs.getLong("order_id"));
        p.setProvider(rs.getString("provider"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setTransactionId(rs.getString("transaction_id"));
        p.setAmount(rs.getBigDecimal("amount"));
        p.setCurrency(rs.getString("currency"));
        p.setStatus(rs.getString("status"));

        Timestamp pa = rs.getTimestamp("paid_at");
        if (pa != null) p.setPaidAt(pa.toLocalDateTime());

        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) p.setCreatedAt(ca.toLocalDateTime());

        Timestamp ua = rs.getTimestamp("updated_at");
        if (ua != null) p.setUpdatedAt(ua.toLocalDateTime());

        return p;
    }

    private PaymentAttempt mapPaymentAttempt(ResultSet rs) throws SQLException {
        PaymentAttempt a = new PaymentAttempt();
        a.setId(rs.getLong("id"));
        a.setPaymentId(rs.getLong("payment_id"));
        a.setProviderOrderId(rs.getString("provider_order_id"));
        a.setProviderPaymentId(rs.getString("provider_payment_id"));
        a.setProviderSignature(rs.getString("provider_signature"));
        a.setStatus(rs.getString("status"));
        a.setErrorCode(rs.getString("error_code"));
        a.setErrorMessage(rs.getString("error_message"));

        Timestamp ca = rs.getTimestamp("created_at");
        if (ca != null) a.setCreatedAt(ca.toLocalDateTime());

        return a;
    }
}
