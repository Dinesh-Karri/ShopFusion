package com.shopfusion.controller;

import com.shopfusion.model.ProductReview;
import com.shopfusion.model.User;
import com.shopfusion.service.ReviewService;
import com.shopfusion.service.impl.ReviewServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller for Customer Review Management ("My Reviews").
 * Routes:
 * - GET /reviews       : Displays all reviews submitted by the authenticated customer.
 * - GET /my-reviews    : Alias for /reviews.
 */
@WebServlet(name = "CustomerReviewServlet", urlPatterns = {"/reviews", "/my-reviews", "/reviews/customer"})
public class CustomerReviewServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(CustomerReviewServlet.class.getName());

    private ReviewService reviewService;

    public CustomerReviewServlet() {
    }

    public CustomerReviewServlet(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @Override
    public void init() throws ServletException {
        if (this.reviewService == null) {
            this.reviewService = new ReviewServiceImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Authenticate user from session ONLY - never trust parameters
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
            // Optional single review lookup (with strict IDOR protection)
            String reviewIdParam = request.getParameter("reviewId");
            if (reviewIdParam == null) {
                reviewIdParam = request.getParameter("id");
            }

            if (reviewIdParam != null && !reviewIdParam.trim().isEmpty()) {
                try {
                    Long reviewId = Long.parseLong(reviewIdParam.trim());
                    ProductReview singleReview = reviewService.getCustomerReviewDetails(userId, reviewId);
                    if (singleReview == null) {
                        // Return 404 to avoid leaking existence of another user's review (IDOR protection)
                        response.sendError(HttpServletResponse.SC_NOT_FOUND, "Review not found or unauthorized.");
                        return;
                    }
                    request.setAttribute("selectedReview", singleReview);
                } catch (NumberFormatException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid review ID format.");
                    return;
                }
            }

            // Fetch all customer reviews strictly by authenticated user ID
            List<ProductReview> reviews = reviewService.getCustomerReviews(userId);

            long pendingCount = reviews.stream().filter(r -> "PENDING".equalsIgnoreCase(r.getStatus())).count();
            long approvedCount = reviews.stream().filter(r -> "APPROVED".equalsIgnoreCase(r.getStatus())).count();
            long rejectedCount = reviews.stream().filter(r -> "REJECTED".equalsIgnoreCase(r.getStatus())).count();

            request.setAttribute("reviews", reviews);
            request.setAttribute("totalCount", reviews.size());
            request.setAttribute("pendingCount", pendingCount);
            request.setAttribute("approvedCount", approvedCount);
            request.setAttribute("rejectedCount", rejectedCount);

            request.getRequestDispatcher("/WEB-INF/views/review/customer-reviews.jsp").forward(request, response);

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading customer reviews for user ID: " + userId, e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "An error occurred loading your reviews.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Customer Review Management is strictly read-only; mutation via POST is forbidden on /reviews
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setStatus(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
        response.getWriter().write("{\"success\":false,\"message\":\"Method Not Allowed. Review management is read-only.\"}");
    }
}
