package com.shopfusion.controller;

import com.shopfusion.model.Product;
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
import java.math.BigDecimal;
import java.util.List;

@WebServlet({"/admin/products", "/admin/products/status", "/admin/products/price", "/admin/products/create"})
public class AdminProductServlet extends HttpServlet {

    private AdminService adminService;

    public AdminProductServlet() {
    }

    public AdminProductServlet(AdminService adminService) {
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
        if ("/admin/products/status".equals(path) || "/admin/products/price".equals(path)) {
            response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            sendJsonResponse(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, false, "Method Not Allowed. Use POST.");
            return;
        }

        List<Product> products = adminService.getAllProducts();
        request.setAttribute("products", products);

        HttpSession session = request.getSession(false);
        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/products.jsp").forward(request, response);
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

        String path = request.getServletPath();
        String clientIp = request.getRemoteAddr();

        if ("/admin/products/status".equals(path)) {
            handleStatusUpdate(request, response, adminUser, clientIp);
        } else if ("/admin/products/price".equals(path)) {
            handlePriceUpdate(request, response, adminUser, clientIp);
        } else if ("/admin/products/create".equals(path)) {
            handleCreateProduct(request, response, adminUser, clientIp);
        } else {
            sendJsonResponse(response, HttpServletResponse.SC_NOT_FOUND, false, "Endpoint not found");
        }
    }

    private void handleCreateProduct(HttpServletRequest request, HttpServletResponse response, User adminUser, String clientIp)
            throws IOException {
        String name = request.getParameter("name");
        String basePriceStr = request.getParameter("basePrice");
        String discountPriceStr = request.getParameter("discountPrice");
        String brandIdStr = request.getParameter("brandId");
        String categoryIdStr = request.getParameter("categoryId");
        String imageUrl = request.getParameter("imageUrl");
        String description = request.getParameter("description");
        String gender = request.getParameter("gender");

        if (name == null || name.isBlank() || basePriceStr == null || basePriceStr.isBlank()) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Name and Base Price are required");
            return;
        }

        try {
            BigDecimal basePrice = new BigDecimal(basePriceStr.trim());
            BigDecimal discountPrice = (discountPriceStr != null && !discountPriceStr.isBlank())
                    ? new BigDecimal(discountPriceStr.trim()) : null;

            Product p = new Product();
            p.setName(name.trim());
            p.setBasePrice(basePrice);
            p.setDiscountPrice(discountPrice);
            p.setImageUrl(imageUrl != null ? imageUrl.trim() : null);
            p.setDescription(description != null ? description.trim() : name.trim());
            p.setGender(gender != null ? gender.trim().toUpperCase() : "UNISEX");
            p.setStatus("ACTIVE");

            if (brandIdStr != null && !brandIdStr.isBlank()) {
                p.setBrandId(Long.parseLong(brandIdStr.trim()));
            }
            if (categoryIdStr != null && !categoryIdStr.isBlank()) {
                p.setCategoryId(Long.parseLong(categoryIdStr.trim()));
            }

            boolean created = adminService.createProduct(p, adminUser.getId(), clientIp);
            if (created) {
                sendJsonResponse(response, HttpServletResponse.SC_OK, true, "Product added successfully");
            } else {
                sendJsonResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, false, "Failed to create product");
            }
        } catch (Exception e) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid input: " + e.getMessage());
        }
    }

    private void handleStatusUpdate(HttpServletRequest request, HttpServletResponse response, User adminUser, String clientIp)
            throws IOException {
        String productIdStr = request.getParameter("productId");
        String status = request.getParameter("status");

        if (productIdStr == null || status == null) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Missing productId or status");
            return;
        }

        try {
            Long productId = Long.parseLong(productIdStr.trim());
            boolean success = adminService.updateProductStatus(productId, status, adminUser.getId(), clientIp);
            if (success) {
                sendJsonResponse(response, HttpServletResponse.SC_OK, true, "Product status updated successfully");
            } else {
                sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Failed to update product status");
            }
        } catch (NumberFormatException e) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid productId format");
        }
    }

    private void handlePriceUpdate(HttpServletRequest request, HttpServletResponse response, User adminUser, String clientIp)
            throws IOException {
        String productIdStr = request.getParameter("productId");
        String basePriceStr = request.getParameter("basePrice");
        String discountPriceStr = request.getParameter("discountPrice");

        if (productIdStr == null || basePriceStr == null) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Missing productId or basePrice");
            return;
        }

        try {
            Long productId = Long.parseLong(productIdStr.trim());
            BigDecimal basePrice = new BigDecimal(basePriceStr.trim());
            BigDecimal discountPrice = (discountPriceStr != null && !discountPriceStr.isBlank())
                    ? new BigDecimal(discountPriceStr.trim()) : null;

            if (basePrice.compareTo(BigDecimal.ZERO) <= 0) {
                sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Base price must be greater than zero");
                return;
            }

            if (discountPrice != null && discountPrice.compareTo(basePrice) >= 0) {
                sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Discount price must be less than base price");
                return;
            }

            boolean success = adminService.updateProductPrices(productId, basePrice, discountPrice, adminUser.getId(), clientIp);
            if (success) {
                sendJsonResponse(response, HttpServletResponse.SC_OK, true, "Product pricing updated successfully");
            } else {
                sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Failed to update product pricing");
            }
        } catch (Exception e) {
            sendJsonResponse(response, HttpServletResponse.SC_BAD_REQUEST, false, "Invalid price numeric format");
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
