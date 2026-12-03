package com.shopfusion.controller;

import com.shopfusion.model.ProductReview;
import com.shopfusion.model.ReviewImage;
import com.shopfusion.model.User;
import com.shopfusion.service.ModerationResult;
import com.shopfusion.service.ReviewModerationService;
import com.shopfusion.service.impl.ReviewModerationServiceImpl;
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
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller handling administrative product review moderation.
 *
 * Routes:
 * - GET  /admin/reviews           -> renders pending reviews moderation dashboard
 * - GET  /admin/reviews/details   -> returns review details and images JSON
 * - POST /admin/reviews/approve   -> approves pending review (PENDING -> APPROVED)
 * - POST /admin/reviews/reject    -> rejects pending review (PENDING -> REJECTED)
 * - GET  /admin                   -> redirects to /admin/reviews
 */
@WebServlet({"/admin/reviews", "/admin/reviews/approve", "/admin/reviews/reject", "/admin/reviews/details"})
public class AdminReviewServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(AdminReviewServlet.class.getName());

    private ReviewModerationService moderationService;

    public AdminReviewServlet() {
    }

    public AdminReviewServlet(ReviewModerationService moderationService) {
        this.moderationService = moderationService;
    }

    @Override
    public void init() throws ServletException {
        if (this.moderationService == null) {
            this.moderationService = new ReviewModerationServiceImpl();
        }
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Enforce admin privileges (defense-in-depth)
        User adminUser = getAuthenticatedAdmin(request);
        if (adminUser == null) {
            sendUnauthorizedOrForbidden(request, response);
            return;
        }

        String path = request.getServletPath();

        // 1. Mutation endpoints strictly forbidden on GET
        if ("/admin/reviews/approve".equals(path) || "/admin/reviews/reject".equals(path)) {
            setupResponseHeaders(response);
            sendJsonError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED",
                    "Method Not Allowed. Review moderation actions require POST.");
            return;
        }

        // 2. Details JSON endpoint for admin modal inspection
        if ("/admin/reviews/details".equals(path)) {
            handleReviewDetailsJson(request, response);
            return;
        }


        // Load pending reviews for moderation dashboard
        List<ProductReview> pendingReviews = moderationService.getPendingReviews();
        int pendingCount = moderationService.countPendingReviews();

        request.setAttribute("pendingReviews", pendingReviews);
        request.setAttribute("pendingCount", pendingCount);

        // Ensure CSRF token is present in session
        HttpSession session = request.getSession(false);
        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/reviews.jsp").forward(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setupResponseHeaders(response);

        // Enforce admin privileges
        User adminUser = getAuthenticatedAdmin(request);
        if (adminUser == null) {
            sendUnauthorizedOrForbidden(request, response);
            return;
        }

        Long adminId = adminUser.getId(); // Authoritative server-side ID only
        String clientIp = request.getRemoteAddr();

        String path = request.getServletPath();
        String actionParam = request.getParameter("action");

        boolean isApprove = "/admin/reviews/approve".equals(path) || "approve".equalsIgnoreCase(actionParam);
        boolean isReject = "/admin/reviews/reject".equals(path) || "reject".equalsIgnoreCase(actionParam);

        if (!isApprove && !isReject) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, "INVALID_ACTION", "Unrecognized moderation action.");
            return;
        }

        // Parse review ID
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            idStr = request.getParameter("reviewId");
        }

        if (idStr == null || idStr.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, ModerationResult.ERROR_INVALID_REVIEW,
                    "Missing required review ID.");
            return;
        }

        Long reviewId;
        try {
            reviewId = Long.parseLong(idStr.trim());
        } catch (NumberFormatException e) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, ModerationResult.ERROR_INVALID_REVIEW,
                    "Invalid review ID format. Must be numeric.");
            return;
        }

        try {
            ModerationResult result;
            if (isApprove) {
                result = moderationService.approveReview(adminId, reviewId, clientIp);
            } else {
                result = moderationService.rejectReview(adminId, reviewId, clientIp);
            }

            if (result.isSuccess()) {
                sendJsonSuccess(response, result.getReviewId(), result.getNewStatus(), result.getMessage());
            } else {
                int httpStatus = mapErrorStatus(result.getErrorCode());
                sendJsonError(response, httpStatus, result.getErrorCode(), result.getMessage());
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error moderating review " + reviewId, e);
            sendJsonError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ModerationResult.ERROR_DATABASE_ERROR, "An error occurred while moderating the review.");
        }
    }

    private void handleReviewDetailsJson(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        setupResponseHeaders(response);
        String idStr = request.getParameter("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, ModerationResult.ERROR_INVALID_REVIEW,
                    "Missing required parameter: id");
            return;
        }

        try {
            long reviewId = Long.parseLong(idStr.trim());
            ProductReview review = moderationService.getReviewByIdForAdmin(reviewId);
            if (review == null) {
                sendJsonError(response, HttpServletResponse.SC_NOT_FOUND, ModerationResult.ERROR_REVIEW_NOT_FOUND,
                        "Review not found.");
                return;
            }

            StringBuilder json = new StringBuilder();
            json.append("{");
            json.append("\"success\":true,");
            json.append("\"id\":").append(review.getId()).append(",");
            json.append("\"productId\":").append(review.getProductId()).append(",");
            json.append("\"productName\":\"").append(escapeJson(review.getProductName())).append("\",");
            json.append("\"userName\":\"").append(escapeJson(review.getUserName())).append("\",");
            json.append("\"userEmail\":\"").append(escapeJson(review.getMaskedEmail())).append("\",");
            json.append("\"rating\":").append(review.getRating()).append(",");
            json.append("\"reviewText\":\"").append(escapeJson(review.getReviewText())).append("\",");
            json.append("\"status\":\"").append(escapeJson(review.getStatus())).append("\",");
            json.append("\"verifiedPurchase\":").append(review.isVerifiedPurchase()).append(",");
            json.append("\"orderNumber\":\"").append(escapeJson(review.getOrderNumber())).append("\",");
            json.append("\"createdAt\":\"").append(review.getCreatedAt() != null ? review.getCreatedAt().toString() : "").append("\",");

            // Attached images
            json.append("\"images\":[");
            List<ReviewImage> imgs = review.getReviewImages();
            if (imgs != null) {
                for (int i = 0; i < imgs.size(); i++) {
                    if (i > 0) json.append(",");
                    json.append("{\"id\":").append(imgs.get(i).getId())
                            .append(",\"imageUrl\":\"").append(escapeJson(imgs.get(i).getImageUrl())).append("\"}");
                }
            }
            json.append("]");
            json.append("}");

            sendJson(response, HttpServletResponse.SC_OK, json.toString());

        } catch (NumberFormatException e) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST, ModerationResult.ERROR_INVALID_REVIEW,
                    "Invalid review ID format.");
        }
    }

    private User getAuthenticatedAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !user.isAdmin()) {
            return null;
        }
        return user;
    }

    private void sendUnauthorizedOrForbidden(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;

        setupResponseHeaders(response);
        if (user == null) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    ModerationResult.ERROR_UNAUTHORIZED, "Authentication required. Please sign in as administrator.");
        } else {
            sendJsonError(response, HttpServletResponse.SC_FORBIDDEN,
                    ModerationResult.ERROR_UNAUTHORIZED, "Access denied. Administrator privileges required.");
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

    private void sendJsonSuccess(HttpServletResponse response, Long reviewId, String newStatus, String message)
            throws IOException {
        String json = String.format(
                "{\"success\":true,\"message\":\"%s\",\"reviewId\":%d,\"status\":\"%s\"}",
                escapeJson(message), reviewId, escapeJson(newStatus)
        );
        sendJson(response, HttpServletResponse.SC_OK, json);
    }

    private void sendJsonError(HttpServletResponse response, int statusCode, String errorCode, String message)
            throws IOException {
        String json = String.format(
                "{\"success\":false,\"errorCode\":\"%s\",\"message\":\"%s\"}",
                escapeJson(errorCode), escapeJson(message)
        );
        sendJson(response, statusCode, json);
    }

    private int mapErrorStatus(String errorCode) {
        if (errorCode == null) return HttpServletResponse.SC_BAD_REQUEST;
        return switch (errorCode) {
            case ModerationResult.ERROR_UNAUTHORIZED,
                 ModerationResult.ERROR_INVALID_ADMIN -> HttpServletResponse.SC_FORBIDDEN;
            case ModerationResult.ERROR_REVIEW_NOT_FOUND -> HttpServletResponse.SC_NOT_FOUND;
            case ModerationResult.ERROR_INVALID_TRANSITION,
                 ModerationResult.ERROR_CONCURRENT_MODIFICATION -> HttpServletResponse.SC_CONFLICT;
            case ModerationResult.ERROR_INVALID_REVIEW -> HttpServletResponse.SC_BAD_REQUEST;
            case ModerationResult.ERROR_DATABASE_ERROR -> HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
            default -> HttpServletResponse.SC_BAD_REQUEST;
        };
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
