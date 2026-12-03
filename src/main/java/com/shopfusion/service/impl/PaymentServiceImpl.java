package com.shopfusion.service.impl;

import com.shopfusion.dao.OrderDAO;
import com.shopfusion.dao.PaymentDAO;
import com.shopfusion.dao.impl.OrderDAOImpl;
import com.shopfusion.dao.impl.PaymentDAOImpl;
import com.shopfusion.model.Order;
import com.shopfusion.model.Payment;
import com.shopfusion.model.PaymentAttempt;
import com.shopfusion.service.PaymentOrderResult;
import com.shopfusion.service.PaymentService;
import com.shopfusion.service.PaymentVerificationResult;
import com.shopfusion.util.DBConnection;
import com.shopfusion.util.PaymentConfig;
import com.shopfusion.util.RazorpayApiException;
import com.shopfusion.util.RazorpayClient;
import com.shopfusion.util.RazorpayOrderResponse;
import com.shopfusion.util.RazorpayPaymentResponse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Locale;

public class PaymentServiceImpl implements PaymentService {

    private final OrderDAO orderDAO;
    private final PaymentDAO paymentDAO;
    private final RazorpayClient razorpayClient;

    public PaymentServiceImpl() {
        this(new OrderDAOImpl(), new PaymentDAOImpl(), new RazorpayClient());
    }

    public PaymentServiceImpl(OrderDAO orderDAO, PaymentDAO paymentDAO, RazorpayClient razorpayClient) {
        this.orderDAO = orderDAO;
        this.paymentDAO = paymentDAO;
        this.razorpayClient = razorpayClient;
    }

    @Override
    public PaymentOrderResult createPaymentOrder(Long userId, Long orderId) {
        // STEP 1: Validate authenticated user ID
        if (userId == null || userId <= 0) {
            return PaymentOrderResult.failure("Authentication required to initiate payment.");
        }
        if (orderId == null || orderId <= 0) {
            return PaymentOrderResult.failure("Invalid order identifier.");
        }

        // STEP 2: Validate Gateway Configuration
        if (!PaymentConfig.isConfigured()) {
            return PaymentOrderResult.failure("Online payment gateway is not configured on this server.");
        }

        // STEP 3: Load local order enforcing ownership
        Order order = orderDAO.findOrderById(orderId, userId);
        if (order == null) {
            return PaymentOrderResult.failure("Order not found or does not belong to your account.");
        }

        // STEP 4: Validate Order Status and Payability
        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            return PaymentOrderResult.failure("This order has already been paid.");
        }
        if ("CANCELLED".equalsIgnoreCase(order.getOrderStatus())) {
            return PaymentOrderResult.failure("This order has been cancelled and cannot be paid.");
        }
        if (!"PLACED".equalsIgnoreCase(order.getOrderStatus()) && !"CONFIRMED".equalsIgnoreCase(order.getOrderStatus())) {
            return PaymentOrderResult.failure("Order is not in a payable status (" + order.getOrderStatus() + ").");
        }

        // STEP 5: Validate Server-Authoritative Amount
        if (order.getTotalAmount() == null || order.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return PaymentOrderResult.failure("Invalid order total amount.");
        }

        // STEP 6: Check existing local payment record (Retry logic)
        Payment existingPayment = paymentDAO.findPaymentByOrderId(orderId);
        Long paymentId;

        if (existingPayment != null) {
            if (existingPayment.isSuccessful() || "PAID".equalsIgnoreCase(existingPayment.getStatus())) {
                return PaymentOrderResult.failure("Payment has already been successfully processed for this order.");
            }
            paymentId = existingPayment.getId();
        } else {
            Payment p = new Payment(
                    orderId,
                    Payment.PROVIDER_RAZORPAY,
                    Payment.METHOD_UPI,
                    order.getTotalAmount(),
                    "INR",
                    Payment.STATUS_PENDING
            );
            paymentId = paymentDAO.createPayment(p);
            if (paymentId == null) {
                return PaymentOrderResult.failure("Failed to initialize payment record in database.");
            }
        }

        // STEP 7: Call Razorpay API to create gateway order
        RazorpayOrderResponse rzpOrder;
        try {
            rzpOrder = razorpayClient.createOrder(order.getTotalAmount(), order.getOrderNumber());
        } catch (RazorpayApiException e) {
            return PaymentOrderResult.failure("Payment gateway error: " + e.getMessage());
        } catch (Exception e) {
            return PaymentOrderResult.failure("Unable to communicate with payment gateway. Please try again.");
        }

        // STEP 8: Create new Payment Attempt audit record
        PaymentAttempt attempt = new PaymentAttempt(paymentId, rzpOrder.getId(), PaymentAttempt.STATUS_CREATED);
        Long attemptId = paymentDAO.createPaymentAttempt(attempt);
        if (attemptId == null) {
            return PaymentOrderResult.failure("Failed to record gateway payment attempt.");
        }

        return PaymentOrderResult.success(
                PaymentConfig.getKeyId(),
                rzpOrder.getId(),
                rzpOrder.getAmount(),
                rzpOrder.getCurrency(),
                order.getOrderNumber(),
                paymentId,
                orderId
        );
    }

    @Override
    public PaymentVerificationResult verifyPayment(Long userId, Long orderId,
                                                   String razorpayOrderId,
                                                   String razorpayPaymentId,
                                                   String razorpaySignature,
                                                   String paymentMethod) {

        // STEP 1: Validate input parameters
        if (userId == null || userId <= 0) {
            return PaymentVerificationResult.failure("Authentication required.");
        }
        if (orderId == null || orderId <= 0) {
            return PaymentVerificationResult.failure("Invalid order identifier.");
        }
        if (razorpayOrderId == null || razorpayOrderId.isBlank()
                || razorpayPaymentId == null || razorpayPaymentId.isBlank()
                || razorpaySignature == null || razorpaySignature.isBlank()) {
            return PaymentVerificationResult.failure("Missing required payment verification parameters.");
        }

        // STEP 2: Load local order and verify ownership
        Order order = orderDAO.findOrderById(orderId, userId);
        if (order == null) {
            return PaymentVerificationResult.failure("Order not found or does not belong to your account.");
        }

        // STEP 3: Idempotency check: Already paid order
        if ("PAID".equalsIgnoreCase(order.getPaymentStatus())) {
            return PaymentVerificationResult.success(
                    order.getOrderNumber(),
                    orderId,
                    null,
                    razorpayPaymentId.trim(),
                    true,
                    "Order has already been paid successfully."
            );
        }

        // STEP 4: Find matching payment attempt by provider order ID
        PaymentAttempt attempt = paymentDAO.findAttemptByProviderOrderId(razorpayOrderId.trim());
        if (attempt == null) {
            return PaymentVerificationResult.failure("No matching payment attempt found for Razorpay order ID.");
        }

        // STEP 5: Confirm attempt belongs to this local order
        Payment payment = paymentDAO.findPaymentById(attempt.getPaymentId());
        if (payment == null || !orderId.equals(payment.getOrderId())) {
            return PaymentVerificationResult.failure("Payment attempt does not belong to the specified order.");
        }

        // STEP 6: Idempotency check: Attempt already marked SUCCESS
        if (attempt.isSuccessful()) {
            return PaymentVerificationResult.success(
                    order.getOrderNumber(),
                    orderId,
                    payment.getId(),
                    attempt.getProviderPaymentId(),
                    true,
                    "Payment was already verified successfully."
            );
        }

        // STEP 7: Cryptographic Signature Verification
        boolean isSignatureValid = razorpayClient.verifySignature(
                razorpayOrderId.trim(),
                razorpayPaymentId.trim(),
                razorpaySignature.trim()
        );

        if (!isSignatureValid) {
            // Mark attempt FAILED, preserve order in PLACED / PENDING for retry
            paymentDAO.updatePaymentAttemptFailure(
                    attempt.getId(),
                    razorpayPaymentId.trim(),
                    razorpaySignature.trim(),
                    "SIGNATURE_MISMATCH",
                    "Cryptographic HMAC-SHA256 signature verification failed."
            );

            return PaymentVerificationResult.failure("Payment signature verification failed. Payment was rejected.");
        }

        // STEP 8: Signature is VALID -> Perform Server-to-Server Gateway Verification
        //
        // After local HMAC verification, we now independently verify the payment status
        // directly with Razorpay's server. This prevents accepting payments that are:
        // - Not yet captured (only authorized)
        // - For a different amount than expected
        // - For a different currency
        // - Belonging to a different Razorpay order
        //
        RazorpayPaymentResponse gatewayPayment = null;
        try {
            gatewayPayment = razorpayClient.fetchPayment(razorpayPaymentId.trim());
        } catch (RazorpayApiException e) {
            // Gateway returned a controlled error (e.g. 404 not found, auth failure)
            paymentDAO.updatePaymentAttemptFailure(
                    attempt.getId(),
                    razorpayPaymentId.trim(),
                    razorpaySignature.trim(),
                    "GATEWAY_FETCH_ERROR",
                    "Server-to-server payment verification failed: " + e.getMessage()
            );
            return PaymentVerificationResult.failure("Payment could not be verified with payment gateway. Please try again.");
        } catch (Exception e) {
            // Network error or unexpected failure — do NOT mark payment successful
            paymentDAO.updatePaymentAttemptFailure(
                    attempt.getId(),
                    razorpayPaymentId.trim(),
                    razorpaySignature.trim(),
                    "GATEWAY_UNAVAILABLE",
                    "Payment gateway unreachable during server verification."
            );
            return PaymentVerificationResult.failure("Payment gateway is temporarily unavailable. Please try again later.");
        }

        // STEP 8a: Verify gateway payment ID matches the client-provided payment ID
        if (!razorpayPaymentId.trim().equals(gatewayPayment.getId())) {
            paymentDAO.updatePaymentAttemptFailure(
                    attempt.getId(), razorpayPaymentId.trim(), razorpaySignature.trim(),
                    "PAYMENT_ID_MISMATCH", "Gateway payment ID does not match client-provided payment ID.");
            return PaymentVerificationResult.failure("Payment verification failed due to payment identity mismatch.");
        }

        // STEP 8b: Verify gateway order ID matches expected provider order ID
        if (attempt.getProviderOrderId() != null && !attempt.getProviderOrderId().equals(gatewayPayment.getOrderId())) {
            paymentDAO.updatePaymentAttemptFailure(
                    attempt.getId(), razorpayPaymentId.trim(), razorpaySignature.trim(),
                    "ORDER_ID_MISMATCH", "Gateway order ID does not match expected provider order ID.");
            return PaymentVerificationResult.failure("Payment verification failed due to order identity mismatch.");
        }

        // STEP 8c: Verify payment status is 'captured' and captured flag is true
        if (!gatewayPayment.isFullyCaptured()) {
            paymentDAO.updatePaymentAttemptFailure(
                    attempt.getId(), razorpayPaymentId.trim(), razorpaySignature.trim(),
                    "NOT_CAPTURED", "Gateway payment status: " + gatewayPayment.getStatus() + ", captured: " + gatewayPayment.isCaptured());
            return PaymentVerificationResult.failure("Payment has not been captured by the payment gateway.");
        }

        // STEP 8d: Verify amount matches local order total (converted to paise)
        long expectedAmountPaise = order.getTotalAmount()
                .multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.UNNECESSARY)
                .longValueExact();
        if (gatewayPayment.getAmount() != expectedAmountPaise) {
            paymentDAO.updatePaymentAttemptFailure(
                    attempt.getId(), razorpayPaymentId.trim(), razorpaySignature.trim(),
                    "AMOUNT_MISMATCH", "Expected " + expectedAmountPaise + " paise, gateway reported " + gatewayPayment.getAmount() + " paise.");
            return PaymentVerificationResult.failure("Payment amount does not match order total.");
        }

        // STEP 8e: Verify currency is INR
        if (!"INR".equalsIgnoreCase(gatewayPayment.getCurrency())) {
            paymentDAO.updatePaymentAttemptFailure(
                    attempt.getId(), razorpayPaymentId.trim(), razorpaySignature.trim(),
                    "CURRENCY_MISMATCH", "Expected INR, gateway reported " + gatewayPayment.getCurrency());
            return PaymentVerificationResult.failure("Payment currency does not match expected currency.");
        }

        // STEP 9: All Gateway Verifications Passed -> Extract actual payment method from gateway
        String gatewayMethod = gatewayPayment.getMethod();
        String normalizedMethod = normalizePaymentMethod(
                gatewayMethod != null && !gatewayMethod.isBlank() ? gatewayMethod : paymentMethod
        );

        // STEP 10: Execute Atomic Single-Connection JDBC Transaction
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Update payments table: status = SUCCESS
            boolean paymentUpdated = paymentDAO.updatePaymentSuccess(
                    conn,
                    payment.getId(),
                    razorpayPaymentId.trim(),
                    normalizedMethod
            );
            if (!paymentUpdated) {
                conn.rollback();
                return PaymentVerificationResult.failure("Failed to update payment status.");
            }

            // 2. Update payment_attempts table: status = SUCCESS
            boolean attemptUpdated = paymentDAO.updatePaymentAttemptSuccess(
                    conn,
                    attempt.getId(),
                    razorpayPaymentId.trim(),
                    razorpaySignature.trim()
            );
            if (!attemptUpdated) {
                conn.rollback();
                return PaymentVerificationResult.failure("Failed to update payment attempt status.");
            }

            // 3. Update orders table: payment_status = PAID, order_status = CONFIRMED
            boolean orderUpdated = orderDAO.updatePaymentAndOrderStatus(conn, orderId, "PAID", "CONFIRMED");
            if (!orderUpdated) {
                conn.rollback();
                return PaymentVerificationResult.failure("Failed to update order status.");
            }

            // Commit all 3 updates atomically
            conn.commit();

            return PaymentVerificationResult.success(
                    order.getOrderNumber(),
                    orderId,
                    payment.getId(),
                    razorpayPaymentId.trim(),
                    false,
                    "Payment verified and order confirmed successfully."
            );

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            e.printStackTrace();
            return PaymentVerificationResult.failure("Database error occurred while confirming payment.");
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

    public static String normalizePaymentMethod(String method) {
        if (method == null || method.isBlank()) {
            return Payment.METHOD_UPI;
        }
        String clean = method.trim().toUpperCase(Locale.ROOT);
        return switch (clean) {
            case "CARD", "CREDIT_CARD", "DEBIT_CARD" -> Payment.METHOD_CARD;
            case "NETBANKING", "NET_BANKING", "NB" -> Payment.METHOD_NETBANKING;
            case "WALLET", "WALLETS" -> Payment.METHOD_WALLET;
            case "COD", "CASH" -> Payment.METHOD_COD;
            default -> Payment.METHOD_UPI;
        };
    }
}
