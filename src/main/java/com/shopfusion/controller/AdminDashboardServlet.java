package com.shopfusion.controller;

import com.shopfusion.model.AdminActivityLog;
import com.shopfusion.model.Order;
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
import java.util.List;
import java.util.Map;

/**
 * Controller serving the central ShopFusion Administrator Dashboard.
 *
 * Routes:
 * - GET /admin
 * - GET /admin/dashboard
 */
@WebServlet({"/admin", "/admin/dashboard"})
public class AdminDashboardServlet extends HttpServlet {

    private AdminService adminService;

    public AdminDashboardServlet() {
    }

    public AdminDashboardServlet(AdminService adminService) {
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
            sendUnauthorizedOrForbidden(request, response);
            return;
        }

        Map<String, Object> metrics = adminService.getDashboardMetrics();
        List<Order> recentOrders = adminService.getRecentOrders(5);
        List<AdminActivityLog> recentLogs = adminService.getRecentActivityLogs(10);

        request.setAttribute("metrics", metrics);
        request.setAttribute("recentOrders", recentOrders);
        request.setAttribute("recentLogs", recentLogs);

        HttpSession session = request.getSession(false);
        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }

    private User getAuthenticatedAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !user.isAdmin()) return null;
        return user;
    }

    private void sendUnauthorizedOrForbidden(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login?redirect=" +
                    java.net.URLEncoder.encode(request.getRequestURI(), java.nio.charset.StandardCharsets.UTF_8));
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator privileges required.");
        }
    }
}
