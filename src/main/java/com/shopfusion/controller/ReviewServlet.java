package com.shopfusion.controller;

import com.shopfusion.model.ReviewImageUpload;
import com.shopfusion.model.User;
import com.shopfusion.service.ReviewService;
import com.shopfusion.service.ReviewSubmissionResult;
import com.shopfusion.service.impl.ReviewServiceImpl;
import com.shopfusion.util.ReviewImageValidator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller handling customer product review submissions.
 * Endpoint: POST /review/submit
 */
@WebServlet({"/review/submit", "/reviews/submit"})
@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,      // 5 MB max per individual file
        maxRequestSize = 30 * 1024 * 1024,  // 30 MB max total request
        fileSizeThreshold = 1024 * 1024     // 1 MB buffer threshold
)
public class ReviewServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ReviewServlet.class.getName());

    private ReviewService reviewService;

    public ReviewServlet() {
    }

    public ReviewServlet(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @Override
    public void init() throws ServletException {
        if (this.reviewService == null) {
            this.reviewService = new ReviewServiceImpl();
        }
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setupResponseHeaders(response);
        sendJsonError(response, HttpServletResponse.SC_METHOD_NOT_ALLOWED, "METHOD_NOT_ALLOWED",
                "Method Not Allowed. Review submission requires POST.");
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        setupResponseHeaders(response);

        // 1. Enforce authenticated customer session
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (user == null || user.getId() == null) {
            sendJsonError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    ReviewSubmissionResult.ERROR_INVALID_USER,
                    "Authentication required. Please sign in to submit a review.");
            return;
        }

        // Authoritative user ID from session ONLY - never from request parameters
        Long userId = user.getId();

        // 2. Parse & safely validate productId
        boolean multipart = isMultipart(request);
        String productIdStr = request.getParameter("productId");
        if ((productIdStr == null || productIdStr.trim().isEmpty()) && multipart) {
            productIdStr = readPartValue(request, "productId");
        }

        if (productIdStr == null || productIdStr.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                    ReviewSubmissionResult.ERROR_INVALID_PRODUCT,
                    "Missing required parameter: productId.");
            return;
        }

        Long productId;
        try {
            productId = Long.parseLong(productIdStr.trim());
        } catch (NumberFormatException e) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                    ReviewSubmissionResult.ERROR_INVALID_PRODUCT,
                    "Invalid productId format. Must be numeric.");
            return;
        }

        // 3. Parse & safely validate rating
        String ratingStr = request.getParameter("rating");
        if ((ratingStr == null || ratingStr.trim().isEmpty()) && multipart) {
            ratingStr = readPartValue(request, "rating");
        }

        if (ratingStr == null || ratingStr.trim().isEmpty()) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                    ReviewSubmissionResult.ERROR_INVALID_RATING,
                    "Missing required parameter: rating.");
            return;
        }

        Integer rating;
        try {
            rating = Integer.parseInt(ratingStr.trim());
        } catch (NumberFormatException e) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                    ReviewSubmissionResult.ERROR_INVALID_RATING,
                    "Invalid rating format. Must be an integer between 1 and 5.");
            return;
        }

        // 4. Extract review text (optional; orderId, status, and reviewId are intentionally NOT accepted)
        String reviewText = request.getParameter("reviewText");
        if (reviewText == null && multipart) {
            reviewText = readPartValue(request, "reviewText");
        }

        // 5. Extract uploaded images (if multipart)
        List<ReviewImageUpload> imageUploads = new ArrayList<>();
        if (multipart) {
            try {
                Collection<Part> parts = request.getParts();
                for (Part part : parts) {
                    String partName = part.getName();
                    if ("images".equalsIgnoreCase(partName) || "image".equalsIgnoreCase(partName) || "images[]".equalsIgnoreCase(partName)) {
                        String submittedName = part.getSubmittedFileName();
                        if (submittedName != null && !submittedName.trim().isEmpty() && part.getSize() > 0) {
                            if (part.getSize() > ReviewImageValidator.MAX_FILE_SIZE) {
                                sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                                        ReviewSubmissionResult.ERROR_IMAGE_TOO_LARGE,
                                        "Image file exceeds maximum allowed size of 5 MB.");
                                return;
                            }
                            byte[] bytes = part.getInputStream().readAllBytes();
                            imageUploads.add(new ReviewImageUpload(bytes, submittedName));
                        }
                    }
                }
            } catch (IllegalStateException | ServletException e) {
                sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                        ReviewSubmissionResult.ERROR_IMAGE_TOO_LARGE,
                        "Uploaded file or request size exceeds the maximum limit.");
                return;
            }
        }

        if (imageUploads.size() > ReviewImageValidator.MAX_IMAGES_PER_REVIEW) {
            sendJsonError(response, HttpServletResponse.SC_BAD_REQUEST,
                    ReviewSubmissionResult.ERROR_TOO_MANY_IMAGES,
                    "Maximum " + ReviewImageValidator.MAX_IMAGES_PER_REVIEW + " images allowed per review.");
            return;
        }

        // 6. Ensure real webapp storage path is configured on ReviewServiceImpl if applicable
        if (reviewService instanceof ReviewServiceImpl rsi && rsi.getUploadDirectory() == null) {
            String realPath = request.getServletContext().getRealPath("/uploads/reviews");
            if (realPath != null) {
                rsi.setUploadDirectory(Path.of(realPath));
            }
        }

        // 7. Delegate to ReviewService
        try {
            ReviewSubmissionResult result = reviewService.submitReviewWithUploads(userId, productId, rating, reviewText, imageUploads);

            if (result.isSuccess()) {
                sendJsonSuccess(response, result.getReviewId(), result.getProductId(), result.getMessage());
            } else {
                int httpStatus = mapErrorStatus(result.getErrorCode());
                sendJsonError(response, httpStatus, result.getErrorCode(), result.getMessage());
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error in ReviewServlet for product: " + productId, e);
            sendJsonError(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    ReviewSubmissionResult.ERROR_DATABASE_ERROR,
                    "An unexpected error occurred while processing your review.");
        }
    }

    private boolean isMultipart(HttpServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null && contentType.toLowerCase().startsWith("multipart/form-data");
    }

    private String readPartValue(HttpServletRequest request, String partName) {
        try {
            Part part = request.getPart(partName);
            if (part != null) {
                return new String(part.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
            }
        } catch (Exception ignored) {
        }
        return null;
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

    private void sendJsonSuccess(HttpServletResponse response, Long reviewId, Long productId, String message)
            throws IOException {
        String json = String.format(
                "{\"success\":true,\"message\":\"%s\",\"reviewId\":%d,\"productId\":%d,\"status\":\"PENDING\"}",
                escapeJson(message), reviewId, productId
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
            case ReviewSubmissionResult.ERROR_INVALID_USER -> HttpServletResponse.SC_UNAUTHORIZED;
            case ReviewSubmissionResult.ERROR_PRODUCT_NOT_FOUND -> HttpServletResponse.SC_NOT_FOUND;
            case ReviewSubmissionResult.ERROR_ALREADY_REVIEWED -> HttpServletResponse.SC_CONFLICT;
            case ReviewSubmissionResult.ERROR_NOT_PURCHASED,
                 ReviewSubmissionResult.ERROR_ORDER_NOT_DELIVERED -> HttpServletResponse.SC_FORBIDDEN;
            case ReviewSubmissionResult.ERROR_INVALID_PRODUCT,
                 ReviewSubmissionResult.ERROR_INVALID_RATING,
                 ReviewSubmissionResult.ERROR_INVALID_REVIEW_TEXT,
                 ReviewSubmissionResult.ERROR_INVALID_IMAGE,
                 ReviewSubmissionResult.ERROR_TOO_MANY_IMAGES,
                 ReviewSubmissionResult.ERROR_IMAGE_TOO_LARGE -> HttpServletResponse.SC_BAD_REQUEST;
            case ReviewSubmissionResult.ERROR_FILE_STORAGE_ERROR,
                 ReviewSubmissionResult.ERROR_DATABASE_ERROR -> HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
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
