package com.shopfusion.controller;

import com.shopfusion.model.User;
import com.shopfusion.model.Wishlist;
import com.shopfusion.model.WishlistItem;
import com.shopfusion.service.WishlistOperationResult;
import com.shopfusion.service.WishlistService;
import com.shopfusion.service.impl.WishlistServiceImpl;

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
 * Controller handling customer Wishlist views and mutations.
 *
 * Routes:
 * - GET  /wishlist        : Read-only Customer Wishlist page
 * - POST /wishlist/add    : Add product to authenticated customer's wishlist
 * - POST /wishlist/remove : Remove product from customer's wishlist (ownership-safe)
 * - POST /wishlist/toggle : Toggle product in customer's wishlist
 */
@WebServlet(name = "WishlistServlet", urlPatterns = {"/wishlist", "/wishlist/add", "/wishlist/remove", "/wishlist/toggle"})
public class WishlistServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(WishlistServlet.class.getName());

    private WishlistService wishlistService;

    public WishlistServlet() {
    }

    public WishlistServlet(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @Override
    public void init() throws ServletException {
        if (this.wishlistService == null) {
            this.wishlistService = new WishlistServiceImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();

        // Enforce HTTP Method Safety: GET on mutation endpoints is strictly rejected
        if ("/wishlist/add".equals(path) || "/wishlist/remove".equals(path) || "/wishlist/toggle".equals(path)) {
            setupResponseHeaders(response);
            sendJsonError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED",
                    "Method Not Allowed. Wishlist mutations require POST.");
            return;
        }

        if (!"/wishlist".equals(path)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "Page Not Found");
            return;
        }

        // 1. Authenticate customer from session ONLY
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (user == null || user.getId() == null) {
            String target = request.getRequestURI();
            if (request.getQueryString() != null) {
                target += "?" + request.getQueryString();
            }
            response.sendRedirect(request.getContextPath() + "/auth/login?redirect=" +
                    URLEncoder.encode(target, StandardCharsets.UTF_8));
            return;
        }

        Long userId = user.getId();

        try {
            // Strictly read-only data assembly: does not create persistent DB records if empty
            Wishlist wishlist = wishlistService.getCustomerWishlist(userId);
            List<WishlistItem> items = (wishlist != null && wishlist.getItems() != null)
                    ? wishlist.getItems()
                    : wishlistService.getWishlistItems(userId);
            int itemCount = (wishlist != null && wishlist.getItems() != null)
                    ? wishlist.getItems().size()
                    : wishlistService.getWishlistCount(userId);

            request.setAttribute("wishlist", wishlist);
            request.setAttribute("wishlistItems", items);
            request.setAttribute("wishlistItemCount", itemCount);

            // Forward to view placeholder (JSP creation isolated for Step 8C)
            request.getRequestDispatcher("/WEB-INF/views/wishlist/wishlist.jsp").forward(request, response);

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error in WishlistServlet doGet for user: " + userId, e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An error occurred while loading your wishlist.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setupResponseHeaders(response);
        String path = request.getServletPath();

        // POST /wishlist is not supported (only /wishlist/add, /wishlist/remove, /wishlist/toggle)
        if ("/wishlist".equals(path)) {
            sendJsonError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED",
                    "Method Not Allowed. View wishlist requires GET.");
            return;
        }

        // 1. Authenticate user from session ONLY - never trust browser-supplied identity
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (user == null || user.getId() == null) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    WishlistOperationResult.UNAUTHORIZED,
                    "Authentication required. Please sign in to manage your wishlist.");
            return;
        }

        // Authoritative user ID from session ONLY - browser params (userId, wishlistId, ownerId) are ignored
        Long userId = user.getId();

        // 2. Validate and parse productId
        String productIdParam = request.getParameter("productId");
        if (productIdParam == null || productIdParam.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                    WishlistOperationResult.INVALID_PRODUCT,
                    "Missing required parameter: productId.");
            return;
        }

        Long productId;
        try {
            productId = Long.parseLong(productIdParam.trim());
            if (productId <= 0) {
                sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                        WishlistOperationResult.INVALID_PRODUCT,
                        "Invalid productId. Product ID must be a positive integer.");
                return;
            }
        } catch (NumberFormatException e) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                    WishlistOperationResult.INVALID_PRODUCT,
                    "Invalid productId format. Must be numeric.");
            return;
        }

        // 3. Dispatch action based on route
        try {
            WishlistOperationResult result;
            switch (path) {
                case "/wishlist/add" -> result = wishlistService.addProductToWishlist(userId, productId);
                case "/wishlist/remove" -> result = wishlistService.removeProductFromWishlist(userId, productId);
                case "/wishlist/toggle" -> result = wishlistService.toggleProductInWishlist(userId, productId);
                default -> {
                    sendJsonError(response, HttpServletResponse.SC_NOT_FOUND, "NOT_FOUND", "Endpoint not found.");
                    return;
                }
            }

            if (!result.isSuccess() && !WishlistOperationResult.NOT_IN_WISHLIST.equals(result.getStatus())) {
                int httpStatus = mapErrorStatus(result);
                sendJsonError(response, httpStatus, result.getStatus(), result.getMessage());
                return;
            }

            sendJsonSuccess(response, result.getStatus(), result.getMessage(), result.getWishlistCount(), result.isInWishlist());

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error processing wishlist mutation on path " + path + " for product " + productId, e);
            sendJsonError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    WishlistOperationResult.DATABASE_ERROR,
                    "An unexpected error occurred while processing your request.");
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupResponseHeaders(resp);
        sendJsonError(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "Method Not Allowed.");
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setupResponseHeaders(resp);
        sendJsonError(resp, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED", "Method Not Allowed.");
    }

    private int mapErrorStatus(WishlistOperationResult result) {
        String status = result.getStatus();
        if (WishlistOperationResult.INVALID_PRODUCT.equals(status)) {
            // Check if it's catalog non-existence vs bad input
            if (result.getMessage() != null && result.getMessage().toLowerCase().contains("does not exist")) {
                return HttpServletResponse.SC_NOT_FOUND;
            }
            return HttpServletResponse.SC_BAD_REQUEST;
        }
        if (WishlistOperationResult.INVALID_USER.equals(status) || WishlistOperationResult.UNAUTHORIZED.equals(status)) {
            return HttpServletResponse.SC_UNAUTHORIZED;
        }
        if (WishlistOperationResult.DATABASE_ERROR.equals(status)) {
            return HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        }
        return HttpServletResponse.SC_BAD_REQUEST;
    }

    private void setupResponseHeaders(HttpServletResponse response) {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }

    private void sendJsonSuccess(HttpServletResponse response, String status, String message, int itemCount, boolean inWishlist)
            throws IOException {
        String json = String.format(
                "{\"success\":true,\"status\":\"%s\",\"message\":\"%s\",\"itemCount\":%d,\"inWishlist\":%b}",
                escapeJson(status), escapeJson(message), itemCount, inWishlist
        );
        sendJson(response, HttpServletResponse.SC_OK, json);
    }

    private void sendJsonError(HttpServletResponse response, int statusCode, String status, String message)
            throws IOException {
        String json = String.format(
                "{\"success\":false,\"status\":\"%s\",\"message\":\"%s\"}",
                escapeJson(status), escapeJson(message)
        );
        sendJson(response, statusCode, json);
    }

    private void sendJson(HttpServletResponse response, int statusCode, String json) throws IOException {
        response.setStatus(statusCode);
        PrintWriter writer = response.getWriter();
        writer.write(json);
        writer.flush();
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
