package com.shopfusion.controller;

import com.shopfusion.model.User;
import com.shopfusion.service.PaymentOrderResult;
import com.shopfusion.service.PaymentService;
import com.shopfusion.service.PaymentVerificationResult;
import com.shopfusion.service.impl.PaymentServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller handling online payment transactions and gateway responses.
 *
 * Supported Endpoints:
 * - POST /payment/create-order : Initiates a Razorpay payment order for an existing local order.
 * - POST /payment/verify       : Validates cryptographic signature and finalizes payment.
 */
@WebServlet(name = "PaymentServlet", urlPatterns = {"/payment/create-order", "/payment/verify"})
public class PaymentServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(PaymentServlet.class.getName());

    private PaymentService paymentService;

    public PaymentServlet() {
    }

    public PaymentServlet(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @Override
    public void init() throws ServletException {
        if (this.paymentService == null) {
            this.paymentService = new PaymentServiceImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setupResponseHeaders(response);
        sendJsonError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                "Method Not Allowed. Payment endpoints require POST.");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        setupResponseHeaders(response);

        // Authenticate session user
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (user == null || user.getId() == null) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Authentication required. Please sign in to proceed.");
            return;
        }

        Long userId = user.getId();
        String path = request.getServletPath();

        try {
            if ("/payment/create-order".equals(path)) {
                handleCreateOrder(request, response, userId);
            } else if ("/payment/verify".equals(path)) {
                handleVerifyPayment(request, response, userId);
            } else {
                sendJsonError(response, HttpServletResponse.SC_NOT_FOUND, "Payment endpoint not found.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error in PaymentServlet for path: " + path, e);
            sendJsonError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred while processing your payment request.");
        }
    }

    /**
     * Handles POST /payment/create-order
     */
    private void handleCreateOrder(HttpServletRequest request, HttpServletResponse response, Long userId)
            throws IOException {
        String orderIdStr = request.getParameter("orderId");
        if (orderIdStr == null || orderIdStr.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Missing required parameter: orderId.");
            return;
        }

        Long orderId;
        try {
            orderId = Long.parseLong(orderIdStr.trim());
        } catch (NumberFormatException e) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid orderId format. Must be numeric.");
            return;
        }

        if (orderId <= 0) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid orderId. Must be greater than zero.");
            return;
        }

        PaymentOrderResult result = paymentService.createPaymentOrder(userId, orderId);

        if (result.isSuccess()) {
            LOGGER.info("Payment order initiated successfully for order ID: " + orderId);
            StringBuilder json = new StringBuilder(256);
            json.append("{")
                    .append("\"success\":true,")
                    .append("\"keyId\":\"").append(escapeJson(result.getKeyId())).append("\",")
                    .append("\"razorpayOrderId\":\"").append(escapeJson(result.getRazorpayOrderId())).append("\",")
                    .append("\"amount\":").append(result.getAmountInPaise()).append(",")
                    .append("\"currency\":\"").append(escapeJson(result.getCurrency())).append("\",")
                    .append("\"orderNumber\":\"").append(escapeJson(result.getOrderNumber())).append("\",")
                    .append("\"paymentId\":").append(result.getPaymentId() != null ? result.getPaymentId() : "null").append(",")
                    .append("\"orderId\":").append(result.getOrderId())
                    .append("}");

            sendJson(response, HttpServletResponse.SC_OK, json.toString());
        } else {
            int statusCode = mapCreateOrderErrorStatus(result.getMessage());
            LOGGER.warning("Payment order initiation failed for order ID: " + orderId + ", reason: " + result.getMessage());
            sendJsonError(response, statusCode, result.getMessage());
        }
    }

    /**
     * Handles POST /payment/verify
     */
    private void handleVerifyPayment(HttpServletRequest request, HttpServletResponse response, Long userId)
            throws IOException {
        String orderIdStr = request.getParameter("orderId");
        String razorpayOrderId = request.getParameter("razorpay_order_id");
        String razorpayPaymentId = request.getParameter("razorpay_payment_id");
        String razorpaySignature = request.getParameter("razorpay_signature");
        String paymentMethod = request.getParameter("paymentMethod");

        if (orderIdStr == null || orderIdStr.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Missing required parameter: orderId.");
            return;
        }

        Long orderId;
        try {
            orderId = Long.parseLong(orderIdStr.trim());
        } catch (NumberFormatException e) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid orderId format. Must be numeric.");
            return;
        }

        if (orderId <= 0) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid orderId. Must be greater than zero.");
            return;
        }

        if (razorpayOrderId == null || razorpayOrderId.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Missing required parameter: razorpay_order_id.");
            return;
        }
        if (razorpayPaymentId == null || razorpayPaymentId.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Missing required parameter: razorpay_payment_id.");
            return;
        }
        if (razorpaySignature == null || razorpaySignature.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Missing required parameter: razorpay_signature.");
            return;
        }

        PaymentVerificationResult result = paymentService.verifyPayment(
                userId,
                orderId,
                razorpayOrderId.trim(),
                razorpayPaymentId.trim(),
                razorpaySignature.trim(),
                paymentMethod != null ? paymentMethod.trim() : null
        );

        if (result.isSuccess()) {
            String message = result.isAlreadyProcessed() ? "Payment already verified" : "Payment verified successfully";
            LOGGER.info("Payment verification succeeded for order ID: " + orderId + ", alreadyProcessed=" + result.isAlreadyProcessed());

            StringBuilder json = new StringBuilder(128);
            json.append("{")
                    .append("\"success\":true,")
                    .append("\"alreadyProcessed\":").append(result.isAlreadyProcessed()).append(",")
                    .append("\"orderNumber\":\"").append(escapeJson(result.getOrderNumber())).append("\",")
                    .append("\"message\":\"").append(escapeJson(message)).append("\"")
                    .append("}");

            sendJson(response, HttpServletResponse.SC_OK, json.toString());
        } else {
            LOGGER.warning("Payment verification failed for order ID: " + orderId);
            // Controlled failure response without disclosing signature or secret details
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "Payment verification failed");
        }
    }

    private void setupResponseHeaders(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    private void sendJson(HttpServletResponse response, int statusCode, String json) throws IOException {
        response.setStatus(statusCode);
        PrintWriter writer = response.getWriter();
        writer.write(json);
        writer.flush();
    }

    private void sendJsonError(HttpServletResponse response, int statusCode, String message) throws IOException {
        String json = "{\"success\":false,\"message\":\"" + escapeJson(message) + "\"}";
        sendJson(response, statusCode, json);
    }

    private int mapCreateOrderErrorStatus(String message) {
        if (message == null) {
            return HttpServletResponse.SC_BAD_REQUEST;
        }
        String lower = message.toLowerCase();
        if (lower.contains("not found") || lower.contains("does not belong")) {
            return HttpServletResponse.SC_NOT_FOUND;
        }
        if (lower.contains("already paid") || lower.contains("already been paid")
                || lower.contains("already been successfully processed")
                || lower.contains("cancelled") || lower.contains("not in a payable status")) {
            return HttpServletResponse.SC_CONFLICT;
        }
        if (lower.contains("gateway") || lower.contains("communicate with payment gateway")
                || lower.contains("razorpay")) {
            return HttpServletResponse.SC_BAD_GATEWAY;
        }
        if (lower.contains("not configured")) {
            return HttpServletResponse.SC_SERVICE_UNAVAILABLE;
        }
        if (lower.contains("database") || lower.contains("initialize payment record")
                || lower.contains("record gateway payment attempt")) {
            return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        }
        return HttpServletResponse.SC_BAD_REQUEST;
    }

    /**
     * Safely escapes string characters for standard JSON encoding.
     */
    static String escapeJson(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }
}
