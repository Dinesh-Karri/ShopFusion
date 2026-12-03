package com.shopfusion.controller;

import com.shopfusion.model.Banner;
import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Collection;
import com.shopfusion.model.Product;
import com.shopfusion.model.RecentlyViewedProduct;
import com.shopfusion.model.User;
import com.shopfusion.model.WishlistItem;
import com.shopfusion.service.HomeService;
import com.shopfusion.service.RecentlyViewedService;
import com.shopfusion.service.WishlistService;
import com.shopfusion.service.impl.HomeServiceImpl;
import com.shopfusion.service.impl.RecentlyViewedServiceImpl;
import com.shopfusion.service.impl.WishlistServiceImpl;
import com.shopfusion.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(HomeServlet.class.getName());

    private HomeService homeService;
    private RecentlyViewedService recentlyViewedService;
    private WishlistService wishlistService;

    public HomeServlet() {
    }

    public HomeServlet(HomeService homeService) {
        this.homeService = homeService;
    }

    public HomeServlet(HomeService homeService, RecentlyViewedService recentlyViewedService) {
        this.homeService = homeService;
        this.recentlyViewedService = recentlyViewedService;
    }

    public HomeServlet(HomeService homeService, RecentlyViewedService recentlyViewedService, WishlistService wishlistService) {
        this.homeService = homeService;
        this.recentlyViewedService = recentlyViewedService;
        this.wishlistService = wishlistService;
    }

    public void setRecentlyViewedService(RecentlyViewedService recentlyViewedService) {
        this.recentlyViewedService = recentlyViewedService;
    }

    public void setWishlistService(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @Override
    public void init() throws ServletException {
        if (this.homeService == null) {
            this.homeService = new HomeServiceImpl();
        }
        if (this.recentlyViewedService == null) {
            this.recentlyViewedService = new RecentlyViewedServiceImpl();
        }
        if (this.wishlistService == null) {
            this.wishlistService = new WishlistServiceImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // =========================
        // BANNERS
        // =========================

        List<Banner> activeBanners =
                homeService.getActiveBanners();

        List<Banner> promotionalBanners =
                homeService.getPromotionalBanners();


        // =========================
        // CATEGORIES
        // =========================

        List<Category> featuredCategories =
                homeService.getFeaturedCategories();

        List<Category> popularCategories =
                homeService.getPopularCategories();


        // =========================
        // COLLECTIONS
        // =========================

        List<Collection> featuredCollections =
                homeService.getFeaturedCollections();

        List<Collection> seasonalCollections =
                homeService.getSeasonalCollections();


        // =========================
        // PRODUCTS
        // =========================

        List<Product> featuredProducts =
                homeService.getFeaturedProducts();

        List<Product> trendingProducts =
                homeService.getTrendingProducts();

        List<Product> newArrivals =
                homeService.getNewArrivals();

        List<Product> bestSellingProducts =
                homeService.getBestSellingProducts();

        List<Product> saleProducts =
                homeService.getSaleProducts();

        List<Product> flashSaleProducts =
                homeService.getFlashSaleProducts();

        List<Product> dealProducts =
                homeService.getDealProducts();


        // =========================
        // BRANDS
        // =========================

        List<Brand> topBrands =
                homeService.getTopBrands();


        // =========================
        // SEND DATA TO JSP
        // =========================

        request.setAttribute("activeBanners", activeBanners);
        request.setAttribute("promotionalBanners", promotionalBanners);

        request.setAttribute("featuredCategories", featuredCategories);
        request.setAttribute("popularCategories", popularCategories);

        request.setAttribute("featuredCollections", featuredCollections);
        request.setAttribute("seasonalCollections", seasonalCollections);

        request.setAttribute("featuredProducts", featuredProducts);
        request.setAttribute("trendingProducts", trendingProducts);
        request.setAttribute("newArrivals", newArrivals);
        request.setAttribute("bestSellingProducts", bestSellingProducts);
        request.setAttribute("saleProducts", saleProducts);
        request.setAttribute("flashSaleProducts", flashSaleProducts);
        request.setAttribute("dealProducts", dealProducts);

        request.setAttribute("topBrands", topBrands);

        // =========================
        // RECENTLY VIEWED & WISHLIST (AUTHENTICATED CUSTOMERS ONLY)
        // =========================
        HttpSession session = request.getSession(false);
        User loggedInUser = (session != null) ? (User) session.getAttribute("loggedInUser") : null;

        List<RecentlyViewedProduct> recentlyViewedProducts = Collections.emptyList();
        Set<Long> wishlistProductIds = new HashSet<>();

        if (loggedInUser != null && loggedInUser.getId() != null) {
            // Retrieve Recently Viewed products with failure isolation
            if (recentlyViewedService != null) {
                try {
                    recentlyViewedProducts = recentlyViewedService.getRecentlyViewed(loggedInUser.getId(), 8);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Failed to load recently viewed products for user " + loggedInUser.getId(), e);
                    recentlyViewedProducts = Collections.emptyList();
                }
            }

            // Retrieve customer's Wishlist items for heart states
            if (wishlistService != null) {
                try {
                    List<WishlistItem> items = wishlistService.getWishlistItems(loggedInUser.getId());
                    if (items != null) {
                        for (WishlistItem item : items) {
                            wishlistProductIds.add(item.getProductId());
                        }
                    }
                    session.setAttribute("wishlistItemCount", wishlistProductIds.size());
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Failed to load wishlist items for user " + loggedInUser.getId(), e);
                }
            }
        }

        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }

        request.setAttribute("recentlyViewedProducts", recentlyViewedProducts);
        request.setAttribute("wishlistProductIds", wishlistProductIds);


        // =========================
        // FORWARD TO HOME JSP
        // =========================

        request.getRequestDispatcher("/WEB-INF/views/home/home.jsp")
                .forward(request, response);
    }
}
