package com.shopfusion.controller;

import com.shopfusion.model.Category;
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

@WebServlet({"/admin/categories", "/admin/categories/status"})
public class AdminCategoryServlet extends HttpServlet {

    private AdminService adminService;

    public AdminCategoryServlet() {
    }

    public AdminCategoryServlet(AdminService adminService) {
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
        if ("/admin/categories/status".equals(path)) {
            sendJsonResponse(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, false, "Method Not Allowed. Use POST.");
            return;
        }

        List<Category> categories = adminService.getAllCategories();
        request.setAttribute("categories", categories);

        HttpSession session = request.getSession(false);
        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/categories.jsp").forward(request, response);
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

        String categoryIdStr = request.getParameter("categoryId");
        String status = request.getParameter("status");

        if (categoryIdStr == null || status == null) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Missing categoryId or status");
            return;
        }

        try {
            Long categoryId = Long.parseLong(categoryIdStr.trim());
            boolean success = adminService.updateCategoryStatus(categoryId, status, adminUser.getId(), request.getRemoteAddr());
            if (success) {
                sendJsonResponse(response, HttpServletResponse.SC_OK, true, "Category status updated successfully");
            } else {
                sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Failed to update category status");
            }
        } catch (NumberFormatException e) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid categoryId format");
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
