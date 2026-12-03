package com.shopfusion.dao;

import com.shopfusion.model.Payment;
import com.shopfusion.model.PaymentAttempt;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface PaymentDAO {

    // =========================================================================
    // Transaction-Aware Methods (accept external Connection)
    // =========================================================================

    Long createPayment(Connection conn, Payment payment) throws SQLException;

    Long createPaymentAttempt(Connection conn, PaymentAttempt attempt) throws SQLException;

    Payment findPaymentById(Connection conn, Long paymentId) throws SQLException;

    Payment findPaymentByOrderId(Connection conn, Long orderId) throws SQLException;

    Payment findPaymentByProviderOrderId(Connection conn, String providerOrderId) throws SQLException;

    PaymentAttempt findLatestAttemptByPaymentId(Connection conn, Long paymentId) throws SQLException;

    PaymentAttempt findAttemptByProviderOrderId(Connection conn, String providerOrderId) throws SQLException;

    boolean updatePaymentSuccess(Connection conn, Long paymentId, String transactionId, String paymentMethod) throws SQLException;

    boolean updatePaymentFailure(Connection conn, Long paymentId) throws SQLException;

    boolean updatePaymentRefunded(Connection conn, Long paymentId) throws SQLException;

    boolean updatePaymentAttemptSuccess(Connection conn, Long attemptId, String providerPaymentId, String providerSignature) throws SQLException;

    boolean updatePaymentAttemptFailure(Connection conn, Long attemptId, String providerPaymentId,
                                        String providerSignature, String errorCode, String errorMessage) throws SQLException;

    // =========================================================================
    // Standalone Methods (manage their own DBConnection)
    // =========================================================================

    Long createPayment(Payment payment);

    Long createPaymentAttempt(PaymentAttempt attempt);

    Payment findPaymentById(Long paymentId);

    Payment findPaymentByOrderId(Long orderId);

    Payment findPaymentByProviderOrderId(String providerOrderId);

    PaymentAttempt findLatestAttemptByPaymentId(Long paymentId);

    PaymentAttempt findAttemptByProviderOrderId(String providerOrderId);

    List<PaymentAttempt> findAttemptsByPaymentId(Long paymentId);

    boolean updatePaymentSuccess(Long paymentId, String transactionId, String paymentMethod);

    boolean updatePaymentFailure(Long paymentId);

    boolean updatePaymentRefunded(Long paymentId);

    boolean updatePaymentAttemptSuccess(Long attemptId, String providerPaymentId, String providerSignature);

    boolean updatePaymentAttemptFailure(Long attemptId, String providerPaymentId,
                                        String providerSignature, String errorCode, String errorMessage);
}
