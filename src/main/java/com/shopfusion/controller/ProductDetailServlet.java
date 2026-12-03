package com.shopfusion.controller;

import com.shopfusion.model.Product;
import com.shopfusion.model.ProductReview;
import com.shopfusion.model.RatingSummary;
import com.shopfusion.model.User;
import com.shopfusion.service.ProductService;
import com.shopfusion.service.ReviewService;
import com.shopfusion.service.impl.ProductServiceImpl;
import com.shopfusion.service.impl.ReviewServiceImpl;
import com.shopfusion.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.shopfusion.service.RecentlyViewedService;
import com.shopfusion.service.WishlistService;
import com.shopfusion.service.impl.RecentlyViewedServiceImpl;
import com.shopfusion.service.impl.WishlistServiceImpl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/product")
public class ProductDetailServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(ProductDetailServlet.class.getName());

    private ProductService productService;
    private ReviewService reviewService;
    private WishlistService wishlistService;
    private RecentlyViewedService recentlyViewedService;

    public ProductDetailServlet() {
    }

    public ProductDetailServlet(ProductService productService, ReviewService reviewService) {
        this.productService = productService;
        this.reviewService = reviewService;
    }

    public ProductDetailServlet(ProductService productService, ReviewService reviewService, WishlistService wishlistService) {
        this.productService = productService;
        this.reviewService = reviewService;
        this.wishlistService = wishlistService;
    }

    public ProductDetailServlet(ProductService productService, ReviewService reviewService, WishlistService wishlistService, RecentlyViewedService recentlyViewedService) {
        this.productService = productService;
        this.reviewService = reviewService;
        this.wishlistService = wishlistService;
        this.recentlyViewedService = recentlyViewedService;
    }

    public void setRecentlyViewedService(RecentlyViewedService recentlyViewedService) {
        this.recentlyViewedService = recentlyViewedService;
    }

    @Override
    public void init() throws ServletException {
        if (this.productService == null) {
            this.productService = new ProductServiceImpl();
        }
        if (this.reviewService == null) {
            this.reviewService = new ReviewServiceImpl();
        }
        if (this.wishlistService == null) {
            this.wishlistService = new WishlistServiceImpl();
        }
        if (this.recentlyViewedService == null) {
            this.recentlyViewedService = new RecentlyViewedServiceImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isBlank()) {
            request.setAttribute("notFound", true);
            request.setAttribute("errorMessage", "No product was specified. Please explore our product catalog.");
            request.getRequestDispatcher("/WEB-INF/views/product/product-detail.jsp").forward(request, response);
            return;
        }

        Long productId;
        try {
            productId = Long.parseLong(idParam.trim());
        } catch (NumberFormatException e) {
            request.setAttribute("notFound", true);
            request.setAttribute("errorMessage", "The specified product ID is invalid.");
            request.getRequestDispatcher("/WEB-INF/views/product/product-detail.jsp").forward(request, response);
            return;
        }

        Product product = productService.getProductDetailsById(productId);

        if (product == null) {
            request.setAttribute("notFound", true);
            request.setAttribute("errorMessage", "The requested product could not be found or is no longer available.");
            request.getRequestDispatcher("/WEB-INF/views/product/product-detail.jsp").forward(request, response);
            return;
        }

        // Fetch related products from featured/category collection excluding current product
        List<Product> allFeatured = productService.getFeaturedProducts();
        List<Product> relatedProducts = new ArrayList<>();
        if (allFeatured != null) {
            for (Product p : allFeatured) {
                if (!p.getId().equals(product.getId())) {
                    relatedProducts.add(p);
                    if (relatedProducts.size() >= 4) {
                        break;
                    }
                }
            }
        }

        // Reviews & Ratings Integration
        HttpSession session = request.getSession(true);
        CsrfUtil.getOrCreateToken(session);
        User loggedInUser = (session != null) ? (User) session.getAttribute("loggedInUser") : null;

        List<ProductReview> reviews = reviewService.getApprovedReviewsByProductId(productId);
        RatingSummary ratingSummary = reviewService.getRatingSummary(productId);

        boolean canReview = false;
        ProductReview userReview = null;
        String reviewStatusMessage = null;

        if (loggedInUser != null && loggedInUser.getId() != null) {
            userReview = reviewService.getUserReviewForProduct(loggedInUser.getId(), productId);
            if (userReview != null) {
                canReview = false;
                if (ProductReview.STATUS_PENDING.equalsIgnoreCase(userReview.getStatus())) {
                    reviewStatusMessage = "Review submitted and awaiting moderation.";
                } else if (ProductReview.STATUS_APPROVED.equalsIgnoreCase(userReview.getStatus())) {
                    reviewStatusMessage = "Your review is approved and published.";
                } else if (ProductReview.STATUS_REJECTED.equalsIgnoreCase(userReview.getStatus())) {
                    reviewStatusMessage = "Your review was not approved.";
                } else {
                    reviewStatusMessage = "You have already reviewed this product.";
                }
            } else {
                canReview = reviewService.canUserReview(loggedInUser.getId(), productId);
                if (!canReview) {
                    reviewStatusMessage = "You can review this product after your order has been delivered.";
                }
            }
        } else {
            canReview = false;
            reviewStatusMessage = "Sign in to review this product.";
        }

        boolean inWishlist = false;
        if (loggedInUser != null && loggedInUser.getId() != null && wishlistService != null) {
            inWishlist = wishlistService.isProductInWishlist(loggedInUser.getId(), productId);
            int count = wishlistService.getWishlistCount(loggedInUser.getId());
            session.setAttribute("wishlistItemCount", count);
        }

        // Recently Viewed Products Integration (Authenticated Customers Only)
        if (loggedInUser != null && loggedInUser.getId() != null && recentlyViewedService != null) {
            try {
                recentlyViewedService.recordProductView(loggedInUser.getId(), productId);
            } catch (Exception e) {
                // Failure isolation: log error safely, never expose database details or break product rendering
                LOGGER.log(Level.WARNING, "Failed to record recently viewed product for user " + loggedInUser.getId() + " and product " + productId, e);
            }
        }

        request.setAttribute("inWishlist", inWishlist);
        request.setAttribute("product", product);
        request.setAttribute("relatedProducts", relatedProducts);
        request.setAttribute("reviews", reviews);
        request.setAttribute("ratingSummary", ratingSummary);
        request.setAttribute("canReview", canReview);
        request.setAttribute("userReview", userReview);
        request.setAttribute("reviewStatusMessage", reviewStatusMessage);
        request.setAttribute("notFound", false);

        request.getRequestDispatcher("/WEB-INF/views/product/product-detail.jsp").forward(request, response);
    }
}
