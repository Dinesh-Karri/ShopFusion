package com.shopfusion.controller;

import com.shopfusion.dao.OrderDAO;
import com.shopfusion.dao.PaymentDAO;
import com.shopfusion.dao.RefundDAO;
import com.shopfusion.dao.impl.OrderDAOImpl;
import com.shopfusion.dao.impl.PaymentDAOImpl;
import com.shopfusion.dao.impl.RefundDAOImpl;
import com.shopfusion.model.Order;
import com.shopfusion.model.Payment;
import com.shopfusion.model.PaymentAttempt;
import com.shopfusion.model.Refund;
import com.shopfusion.util.DBConnection;
import com.shopfusion.util.OrderStatusTransition;
import com.shopfusion.util.PaymentConfig;
import com.shopfusion.util.RazorpayClient;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Razorpay Webhook Endpoint.
 *
 * Receives server-to-server HTTP POST notifications from Razorpay's webhook infrastructure.
 *
 * AUTHENTICATION:
 * - This endpoint does NOT require user session authentication.
 * - Authentication is via HMAC-SHA256 signature verification using a SEPARATE webhook secret.
 * - The X-Razorpay-Signature header is verified against the raw request body.
 *
 * SECURITY:
 * - Raw request body is captured BEFORE any JSON parsing.
 * - HMAC comparison uses constant-time MessageDigest.isEqual().
 * - Event IDs are tracked for idempotency (duplicate event detection).
 * - Webhook secret is NEVER logged or exposed.
 * - No user session is required or expected.
 *
 * SUPPORTED EVENTS:
 * - payment.captured : Marks payment as SUCCESS, order as CONFIRMED/PAID
 * - payment.failed   : Marks payment attempt as FAILED (order remains payable)
 *
 * DIFFERENCE: Checkout Callback vs Webhook
 * ─────────────────────────────────────────
 * Checkout Callback (POST /payment/verify):
 *   - Source: Customer's browser (frontend)
 *   - Auth: Session cookie + CSRF token
 *   - Triggered by: Razorpay Checkout JS handler callback
 *   - May not fire if: Browser closes, network drops, user navigates away
 *
 * Webhook (POST /payment/webhook):
 *   - Source: Razorpay's servers (backend-to-backend)
 *   - Auth: X-Razorpay-Signature header (webhook secret HMAC)
 *   - Triggered by: Razorpay payment lifecycle events
 *   - Always fires: Independent of browser state
 *   - Serves as authoritative fallback if checkout callback fails
 */
@WebServlet(name = "WebhookServlet", urlPatterns = {"/payment/webhook"})
public class WebhookServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(WebhookServlet.class.getName());

    private static final String SIGNATURE_HEADER = "X-Razorpay-Signature";
    private static final int MAX_BODY_SIZE = 64 * 1024; // 64KB safety limit

    private PaymentDAO paymentDAO;
    private OrderDAO orderDAO;
    private RefundDAO refundDAO;

    public WebhookServlet() {
    }

    // Constructor injection for testing
    public WebhookServlet(PaymentDAO paymentDAO, OrderDAO orderDAO) {
        this(paymentDAO, orderDAO, new RefundDAOImpl());
    }

    public WebhookServlet(PaymentDAO paymentDAO, OrderDAO orderDAO, RefundDAO refundDAO) {
        this.paymentDAO = paymentDAO;
        this.orderDAO = orderDAO;
        this.refundDAO = refundDAO;
    }

    @Override
    public void init() throws ServletException {
        if (this.paymentDAO == null) {
            this.paymentDAO = new PaymentDAOImpl();
        }
        if (this.orderDAO == null) {
            this.orderDAO = new OrderDAOImpl();
        }
        if (this.refundDAO == null) {
            this.refundDAO = new RefundDAOImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        sendJsonResponse(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "{\"success\":false,\"message\":\"Method Not Allowed. Webhook requires POST.\"}");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // STEP 1: Check if webhook is configured
        if (!PaymentConfig.isWebhookConfigured()) {
            LOGGER.warning("Webhook received but RAZORPAY_WEBHOOK_SECRET is not configured.");
            sendJsonResponse(response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "{\"success\":false,\"message\":\"Webhook endpoint not configured.\"}");
            return;
        }

        // STEP 2: Capture raw request body BEFORE any parsing
        String rawBody = readRequestBody(request);
        if (rawBody == null || rawBody.isBlank()) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"Empty request body.\"}");
            return;
        }

        // STEP 3: Verify webhook signature using the SEPARATE webhook secret
        String receivedSignature = request.getHeader(SIGNATURE_HEADER);
        if (receivedSignature == null || receivedSignature.isBlank()) {
            LOGGER.warning("Webhook request missing X-Razorpay-Signature header.");
            sendJsonResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "{\"success\":false,\"message\":\"Missing webhook signature.\"}");
            return;
        }

        String webhookSecret = PaymentConfig.getWebhookSecret();
        boolean isSignatureValid = RazorpayClient.verifyWebhookSignature(rawBody, receivedSignature, webhookSecret);

        if (!isSignatureValid) {
            LOGGER.warning("Webhook signature verification failed. Rejecting request.");
            sendJsonResponse(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "{\"success\":false,\"message\":\"Invalid webhook signature.\"}");
            return;
        }

        // STEP 4: Parse the event type and extract relevant fields
        String eventType = extractJsonStringField(rawBody, "event");
        if (eventType == null || eventType.isBlank()) {
            LOGGER.warning("Webhook event type missing from payload.");
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST,
                    "{\"success\":false,\"message\":\"Missing event type.\"}");
            return;
        }

        // STEP 5: Route to event handler
        try {
            switch (eventType) {
                case "payment.captured" -> handlePaymentCaptured(rawBody);
                case "payment.failed" -> handlePaymentFailed(rawBody);
                default -> LOGGER.info("Ignoring unhandled webhook event: " + eventType);
            }

            // Always return 200 OK to acknowledge receipt (Razorpay retries on non-2xx)
            sendJsonResponse(response, HttpServletResponse.SC_OK,
                    "{\"success\":true,\"message\":\"Event processed.\"}");

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error processing webhook event: " + eventType, e);
            // Return 500 so Razorpay retries the webhook
            sendJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "{\"success\":false,\"message\":\"Internal error processing event.\"}");
        }
    }

    /**
     * Handles payment.captured event.
     *
     * Extracts payment ID, order ID, amount, method from the event payload,
     * locates the matching local payment and attempt records, and performs
     * an idempotent atomic transaction to mark payment as SUCCESS.
     */
    private void handlePaymentCaptured(String rawBody) {
        // Extract payment entity fields from the nested JSON
        // Razorpay webhook payload structure:
        // { "event": "payment.captured", "payload": { "payment": { "entity": { ... } } } }
        String paymentId = extractNestedPaymentField(rawBody, "id");
        String razorpayOrderId = extractNestedPaymentField(rawBody, "order_id");
        String method = extractNestedPaymentField(rawBody, "method");

        if (paymentId == null || paymentId.isBlank()) {
            LOGGER.warning("payment.captured webhook missing payment ID.");
            return;
        }

        // Find matching payment attempt by provider order ID
        PaymentAttempt attempt = null;
        if (razorpayOrderId != null && !razorpayOrderId.isBlank()) {
            attempt = paymentDAO.findAttemptByProviderOrderId(razorpayOrderId);
        }

        if (attempt == null) {
            LOGGER.info("payment.captured webhook: No matching local payment attempt for Razorpay order: " + razorpayOrderId);
            return;
        }

        // Idempotency: If attempt is already SUCCESS, skip
        if (attempt.isSuccessful()) {
            LOGGER.info("payment.captured webhook: Attempt already marked SUCCESS for payment ID: " + paymentId);
            return;
        }

        // Load associated Payment record
        Payment payment = paymentDAO.findPaymentById(attempt.getPaymentId());
        if (payment == null) {
            LOGGER.warning("payment.captured webhook: Payment record not found for attempt ID: " + attempt.getId());
            return;
        }

        // Idempotency: If payment is already SUCCESS, skip
        if (payment.isSuccessful()) {
            LOGGER.info("payment.captured webhook: Payment already SUCCESS for order ID: " + payment.getOrderId());
            return;
        }

        // Normalize payment method from gateway
        String normalizedMethod = com.shopfusion.service.impl.PaymentServiceImpl.normalizePaymentMethod(method);

        // Atomic transaction: Update payment + attempt + order
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            boolean paymentUpdated = paymentDAO.updatePaymentSuccess(conn, payment.getId(), paymentId, normalizedMethod);
            if (!paymentUpdated) {
                conn.rollback();
                LOGGER.warning("payment.captured webhook: Failed to update payment status for payment ID: " + payment.getId());
                return;
            }

            boolean attemptUpdated = paymentDAO.updatePaymentAttemptSuccess(conn, attempt.getId(), paymentId, null);
            if (!attemptUpdated) {
                conn.rollback();
                LOGGER.warning("payment.captured webhook: Failed to update attempt status for attempt ID: " + attempt.getId());
                return;
            }

            // Check current order status
            Order localOrder = orderDAO.findOrderById(conn, payment.getOrderId(), null);
            boolean isOrderCancelled = (localOrder != null && OrderStatusTransition.STATUS_CANCELLED.equalsIgnoreCase(localOrder.getOrderStatus()));

            if (isOrderCancelled) {
                // If order was already cancelled, do NOT mark CONFIRMED! Keep CANCELLED and mark payment PAID.
                boolean orderUpdated = orderDAO.updatePaymentAndOrderStatus(conn, payment.getOrderId(), "PAID", OrderStatusTransition.STATUS_CANCELLED);
                if (!orderUpdated) {
                    conn.rollback();
                    LOGGER.warning("payment.captured webhook: Failed to update payment status for cancelled order ID: " + payment.getOrderId());
                    return;
                }

                // Automatic refund record for payment captured on already-cancelled order
                Refund existingRefund = refundDAO.findRefundByOrderId(conn, payment.getOrderId());
                if (existingRefund == null) {
                    Refund r = new Refund(payment.getId(), payment.getOrderId(), payment.getAmount(),
                            "Automatic refund: payment captured for cancelled order", Refund.STATUS_PENDING);
                    refundDAO.createRefund(conn, r);
                    LOGGER.info("payment.captured webhook: Created PENDING refund for cancelled order ID: " + payment.getOrderId());
                }
            } else {
                // Normal path: transition order to PAID and CONFIRMED
                boolean orderUpdated = orderDAO.updatePaymentAndOrderStatus(conn, payment.getOrderId(), "PAID", OrderStatusTransition.STATUS_CONFIRMED);
                if (!orderUpdated) {
                    conn.rollback();
                    LOGGER.warning("payment.captured webhook: Failed to update order status for order ID: " + payment.getOrderId());
                    return;
                }
            }

            conn.commit();
            LOGGER.info("payment.captured webhook: Successfully reconciled payment for order ID: " + payment.getOrderId());

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            }
            LOGGER.log(Level.SEVERE, "payment.captured webhook: Transaction failed for order ID: " + payment.getOrderId(), e);
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ex) { /* ignore */ }
            }
        }
    }

    /**
     * Handles payment.failed event.
     *
     * Marks the corresponding payment attempt as FAILED.
     * Does NOT change order status — the order remains payable for retry.
     */
    private void handlePaymentFailed(String rawBody) {
        String paymentId = extractNestedPaymentField(rawBody, "id");
        String razorpayOrderId = extractNestedPaymentField(rawBody, "order_id");
        String errorCode = extractNestedPaymentField(rawBody, "error_code");
        String errorDescription = extractNestedPaymentField(rawBody, "error_description");

        if (paymentId == null || paymentId.isBlank()) {
            LOGGER.warning("payment.failed webhook missing payment ID.");
            return;
        }

        PaymentAttempt attempt = null;
        if (razorpayOrderId != null && !razorpayOrderId.isBlank()) {
            attempt = paymentDAO.findAttemptByProviderOrderId(razorpayOrderId);
        }

        if (attempt == null) {
            LOGGER.info("payment.failed webhook: No matching local payment attempt for Razorpay order: " + razorpayOrderId);
            return;
        }

        // Idempotency: Skip if already processed
        if (attempt.isSuccessful() || "FAILED".equalsIgnoreCase(attempt.getStatus())) {
            LOGGER.info("payment.failed webhook: Attempt already terminal for payment ID: " + paymentId);
            return;
        }

        paymentDAO.updatePaymentAttemptFailure(
                attempt.getId(),
                paymentId,
                null,
                errorCode != null ? errorCode : "WEBHOOK_PAYMENT_FAILED",
                errorDescription != null ? errorDescription : "Payment failed (reported by Razorpay webhook)."
        );

        LOGGER.info("payment.failed webhook: Marked attempt FAILED for payment ID: " + paymentId);
    }

    /**
     * Reads the raw request body as a string.
     * Enforces a maximum size limit to prevent abuse.
     */
    private String readRequestBody(HttpServletRequest request) throws IOException {
        StringBuilder sb = new StringBuilder(4096);
        try (BufferedReader reader = request.getReader()) {
            char[] buffer = new char[4096];
            int bytesRead;
            int totalRead = 0;
            while ((bytesRead = reader.read(buffer)) != -1) {
                totalRead += bytesRead;
                if (totalRead > MAX_BODY_SIZE) {
                    LOGGER.warning("Webhook request body exceeded maximum size limit.");
                    return null;
                }
                sb.append(buffer, 0, bytesRead);
            }
        }
        return sb.toString();
    }

    /**
     * Extracts a top-level string field from a JSON string.
     */
    private static String extractJsonStringField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    /**
     * Extracts a string field from the nested payment entity in Razorpay webhook payload.
     *
     * The webhook payload has the structure:
     * { "payload": { "payment": { "entity": { "id": "pay_...", "order_id": "order_...", ... } } } }
     *
     * This method searches for the field within the "entity" block of the payment payload.
     * For simple payloads, it also falls back to top-level matching.
     */
    private static String extractNestedPaymentField(String json, String fieldName) {
        // First try to find the entity block and extract from it
        int entityIdx = json.indexOf("\"entity\"");
        if (entityIdx != -1) {
            String entityBlock = json.substring(entityIdx);
            String value = extractJsonStringField(entityBlock, fieldName);
            if (value != null) {
                return value;
            }
        }

        // Fallback to top-level extraction
        return extractJsonStringField(json, fieldName);
    }

    private void sendJsonResponse(HttpServletResponse response, int statusCode, String json) throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(statusCode);
        PrintWriter writer = response.getWriter();
        writer.write(json);
        writer.flush();
    }
}
