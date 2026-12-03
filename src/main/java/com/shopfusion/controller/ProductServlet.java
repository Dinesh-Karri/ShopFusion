package com.shopfusion.controller;

import com.shopfusion.model.Product;
import com.shopfusion.model.User;
import com.shopfusion.model.WishlistItem;
import com.shopfusion.service.ProductService;
import com.shopfusion.service.WishlistService;
import com.shopfusion.service.impl.ProductServiceImpl;
import com.shopfusion.service.impl.WishlistServiceImpl;
import com.shopfusion.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@WebServlet({"/products", "/categories"})
public class ProductServlet extends HttpServlet {

    private ProductService productService;
    private WishlistService wishlistService;

    public ProductServlet() {
    }

    public ProductServlet(ProductService productService, WishlistService wishlistService) {
        this.productService = productService;
        this.wishlistService = wishlistService;
    }

    @Override
    public void init() throws ServletException {
        if (this.productService == null) {
            this.productService = new ProductServiceImpl();
        }
        if (this.wishlistService == null) {
            this.wishlistService = new WishlistServiceImpl();
        }
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String category =
                request.getParameter("category");

        String brand =
                request.getParameter("brand");

        String search =
                request.getParameter("search");

        List<Product> products;

        if (search != null && !search.isBlank()) {

            products = productService.searchProducts(
                    search.trim()
            );

        } else if (category != null && !category.isBlank()) {

            products = productService.getProductsByCategory(
                    category.trim()
            );

        } else if (brand != null && !brand.isBlank()) {

            try {

                Long brandId =
                        Long.parseLong(brand.trim());

                products =
                        productService.getProductsByBrand(
                                brandId
                        );

            } catch (NumberFormatException e) {

                products = List.of();
            }

        } else {

            products =
                    productService.getAllProducts();
        }

        // Wishlist integration for authenticated customers
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;
        if (user != null && user.getId() != null && wishlistService != null) {
            Set<Long> wishlistProductIds = new HashSet<>();
            List<WishlistItem> items = wishlistService.getWishlistItems(user.getId());
            if (items != null) {
                for (WishlistItem item : items) {
                    wishlistProductIds.add(item.getProductId());
                }
            }
            request.setAttribute("wishlistProductIds", wishlistProductIds);
            session.setAttribute("wishlistItemCount", wishlistProductIds.size());
        }

        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }

        request.setAttribute(
                "products",
                products
        );

        request.getRequestDispatcher(
                "/WEB-INF/views/product/products.jsp"
        ).forward(request, response);
    }
}
