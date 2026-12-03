package com.shopfusion.controller;

import com.shopfusion.model.Order;
import com.shopfusion.model.OrderItem;
import com.shopfusion.model.User;
import com.shopfusion.service.AdminService;
import com.shopfusion.service.impl.AdminServiceImpl;
import com.shopfusion.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet({"/admin/orders", "/admin/orders/details", "/admin/orders/status"})
public class AdminOrderServlet extends HttpServlet {

    private AdminService adminService;

    public AdminOrderServlet() {
    }

    public AdminOrderServlet(AdminService adminService) {
        this.adminService = adminService;
    }

    @Override
    public void init() throws ServletException {
        if (this.adminService == null) {
            this.adminService = new AdminServiceImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User adminUser = getAuthenticatedAdmin(request);
        if (adminUser == null) {
            sendForbidden(response);
            return;
        }

        String path = request.getServletPath();

        if ("/admin/orders/status".equals(path)) {
            sendJsonResponse(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, false, "Method Not Allowed. Use POST.");
            return;
        }

        if ("/admin/orders/details".equals(path)) {
            handleOrderDetails(request, response);
            return;
        }

        // List all orders
        List<Order> orders = adminService.getAllOrders();
        request.setAttribute("orders", orders);

        HttpSession session = request.getSession(false);
        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/orders.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User adminUser = getAuthenticatedAdmin(request);
        if (adminUser == null) {
            sendForbidden(response);
            return;
        }

        if (!validateCsrf(request)) {
            sendJsonResponse(response, HttpServletResponse.SC_FORBIDDEN, false, "CSRF token validation failed");
            return;
        }

        String orderIdStr = request.getParameter("orderId");
        String status = request.getParameter("status");

        if (orderIdStr == null || status == null) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Missing orderId or status");
            return;
        }

        try {
            Long orderId = Long.parseLong(orderIdStr.trim());
            boolean success = adminService.updateOrderStatus(orderId, status, adminUser.getId(), request.getRemoteAddr());
            if (success) {
                sendJsonResponse(response, HttpServletResponse.SC_OK, true, "Order status transitioned to " + status.toUpperCase());
            } else {
                sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid order status transition or order not found");
            }
        } catch (NumberFormatException e) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid orderId format");
        }
    }

    private void handleOrderDetails(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.isBlank()) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Missing order ID");
            return;
        }

        try {
            Long orderId = Long.parseLong(idStr.trim());
            Order order = adminService.getOrderDetails(orderId);
            if (order == null) {
                sendJsonResponse(response, HttpServletResponse.SC_NOT_FOUND, false, "Order not found");
                return;
            }

            response.setContentType("application/json;charset=UTF-8");
            PrintWriter out = response.getWriter();
            StringBuilder sb = new StringBuilder();
            sb.append("{\"success\":true,");
            sb.append("\"id\":").append(order.getId()).append(",");
            sb.append("\"orderNumber\":\"").append(order.getOrderNumber()).append("\",");
            sb.append("\"totalAmount\":").append(order.getTotalAmount()).append(",");
            sb.append("\"orderStatus\":\"").append(order.getOrderStatus()).append("\",");
            sb.append("\"paymentStatus\":\"").append(order.getPaymentStatus()).append("\",");
            sb.append("\"items\":[");
            List<OrderItem> items = order.getItems();
            for (int i = 0; i < items.size(); i++) {
                OrderItem item = items.get(i);
                if (i > 0) sb.append(",");
                String safeName = (item.getProductName() != null ? item.getProductName() : "").replace("\"", "\\\"");
                sb.append("{\"name\":\"").append(safeName).append("\",");
                sb.append("\"sku\":\"").append(item.getSku() != null ? item.getSku() : "").append("\",");
                sb.append("\"quantity\":").append(item.getQuantity()).append(",");
                sb.append("\"unitPrice\":").append(item.getUnitPrice()).append(",");
                sb.append("\"totalPrice\":").append(item.getTotalPrice()).append("}");
            }
            sb.append("]}");
            out.write(sb.toString());
            out.flush();
        } catch (NumberFormatException e) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid order ID format");
        }
    }

    private User getAuthenticatedAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !user.isAdmin()) return null;
        return user;
    }

    private boolean validateCsrf(HttpServletRequest request) {
        return CsrfUtil.isValidToken(request);
    }

    private void sendForbidden(HttpServletResponse response) throws IOException {
        sendJsonResponse(response, HttpServletResponse.SC_FORBIDDEN, false, "Administrator privileges required.");
    }

    private void sendJsonResponse(HttpServletResponse response, int statusCode, boolean success, String message) throws IOException {
        response.setStatus(statusCode);
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.write("{\"success\":" + success + ",\"message\":\"" + message.replace("\"", "\\\"") + "\"}");
        out.flush();
    }
}
