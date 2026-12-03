package com.shopfusion.controller;

import com.shopfusion.dao.impl.OrderDAOImpl;
import com.shopfusion.model.Order;
import com.shopfusion.model.User;
import com.shopfusion.service.OrderCancellationResult;
import com.shopfusion.service.OrderLifecycleService;
import com.shopfusion.service.OrderService;
import com.shopfusion.service.impl.OrderLifecycleServiceImpl;
import com.shopfusion.service.impl.OrderServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller managing customer order views and lifecycle actions:
 * - GET  /orders              : Customer Order History
 * - GET  /order/details       : Single Order Details Snapshot & Tracking Timeline
 * - GET  /orders/details      : Alias for /order/details
 * - POST /order/cancel        : Customer Order Cancellation
 * - POST /orders/cancel       : Alias for /order/cancel
 */
@WebServlet(name = "OrderServlet", urlPatterns = {"/orders", "/orders/track", "/order/details", "/orders/details", "/order/cancel", "/orders/cancel"})
public class OrderServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(OrderServlet.class.getName());

    private OrderService orderService;

    public OrderServlet() {
    }

    // Constructor injection for testing
    public OrderServlet(OrderService orderService) {
        this.orderService = orderService;
    }

    public OrderServlet(OrderLifecycleService orderLifecycleService) {
        this(new OrderServiceImpl(new OrderDAOImpl(), orderLifecycleService));
    }

    @Override
    public void init() throws ServletException {
        if (this.orderService == null) {
            this.orderService = new OrderServiceImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getServletPath();

        if ("/order/cancel".equals(path) || "/orders/cancel".equals(path)) {
            setupResponseHeaders(response);
            sendJsonError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "Method Not Allowed. Order actions require POST.");
            return;
        }

        // 1. Authenticate customer session
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (user == null || user.getId() == null) {
            String target = request.getRequestURI() + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
            response.sendRedirect(request.getContextPath() + "/auth/login?redirect=" + URLEncoder.encode(target, StandardCharsets.UTF_8));
            return;
        }

        try {
            if ("/orders".equals(path) || "/orders/track".equals(path)) {
                handleOrderList(request, response, user.getId());
            } else if ("/order/details".equals(path) || "/orders/details".equals(path)) {
                handleOrderDetails(request, response, user.getId());
            } else {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Page Not Found");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in OrderServlet doGet for path: " + path, e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An unexpected error occurred while loading your order.");
        }
    }

    private void handleOrderList(HttpServletRequest request, HttpServletResponse response, Long userId)
            throws ServletException, IOException {
        List<Order> orders = orderService.getCustomerOrders(userId);
        request.setAttribute("orders", orders);
        request.setAttribute("orderCount", orders.size());
        request.getRequestDispatcher("/WEB-INF/views/order/orders.jsp").forward(request, response);
    }

    private void handleOrderDetails(HttpServletRequest request, HttpServletResponse response, Long userId)
            throws ServletException, IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing required order ID parameter.");
            return;
        }

        Long orderId;
        try {
            orderId = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID format. Must be numeric.");
            return;
        }

        if (orderId <= 0) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid order ID. Must be greater than zero.");
            return;
        }

        Order order = orderService.getCustomerOrderDetails(orderId, userId);
        if (order == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Order not found or does not belong to your account.");
            return;
        }

        boolean isCancellable = orderService.isCancellable(order);
        boolean isPayable = orderService.isPayable(order);

        request.setAttribute("order", order);
        request.setAttribute("isCancellable", isCancellable);
        request.setAttribute("isPayable", isPayable);
        request.getRequestDispatcher("/WEB-INF/views/order/order-details.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        setupResponseHeaders(response);

        // 1. Authenticate customer session
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (user == null || user.getId() == null) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Authentication required. Please sign in to manage your orders.");
            return;
        }

        Long userId = user.getId();
        String path = request.getServletPath();

        try {
            if ("/order/cancel".equals(path) || "/orders/cancel".equals(path)) {
                handleCancelOrder(request, response, userId);
            } else {
                sendJsonError(response, HttpServletResponse.SC_NOT_FOUND, "Endpoint not found.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error in OrderServlet for path: " + path, e);
            sendJsonError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "An unexpected error occurred while processing your request.");
        }
    }

    private void handleCancelOrder(HttpServletRequest request, HttpServletResponse response, Long userId)
            throws IOException {
        String orderIdStr = request.getParameter("orderId");
        String reason = request.getParameter("reason");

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

        OrderCancellationResult result = orderService.cancelOrder(userId, orderId, reason);

        if (result.isSuccess()) {
            StringBuilder json = new StringBuilder(256);
            json.append("{")
                    .append("\"success\":true,")
                    .append("\"alreadyCancelled\":").append(result.isAlreadyCancelled()).append(",")
                    .append("\"orderNumber\":\"").append(escapeJson(result.getOrderNumber())).append("\",")
                    .append("\"orderId\":").append(result.getOrderId()).append(",")
                    .append("\"previousStatus\":\"").append(escapeJson(result.getPreviousStatus())).append("\",")
                    .append("\"newStatus\":\"").append(escapeJson(result.getNewStatus())).append("\",")
                    .append("\"refundInitiated\":").append(result.isRefundInitiated()).append(",")
                    .append("\"refundId\":").append(result.getRefundId() != null ? result.getRefundId() : "null").append(",")
                    .append("\"message\":\"").append(escapeJson(result.getMessage())).append("\"")
                    .append("}");

            sendJson(response, HttpServletResponse.SC_OK, json.toString());
        } else {
            int statusCode = mapCancellationErrorStatus(result.getMessage());
            sendJsonError(response, statusCode, result.getMessage());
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

    private int mapCancellationErrorStatus(String message) {
        if (message == null) return HttpServletResponse.SC_BAD_REQUEST;
        String lower = message.toLowerCase();
        if (lower.contains("not found") || lower.contains("does not belong")) {
            return HttpServletResponse.SC_NOT_FOUND;
        }
        if (lower.contains("already shipped") || lower.contains("delivered") || lower.contains("cannot be cancelled")) {
            return HttpServletResponse.SC_BAD_REQUEST;
        }
        if (lower.contains("database error") || lower.contains("failed to")) {
            return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        }
        return HttpServletResponse.SC_BAD_REQUEST;
    }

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
