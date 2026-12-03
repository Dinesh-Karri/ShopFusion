package com.shopfusion.controller;

import com.shopfusion.model.Cart;
import com.shopfusion.model.User;
import com.shopfusion.service.CartOperationResult;
import com.shopfusion.service.CartService;
import com.shopfusion.service.impl.CartServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(urlPatterns = {"/cart", "/cart/add", "/cart/update", "/cart/remove", "/cart/clear"})
public class CartServlet extends HttpServlet {

    private CartService cartService;

    @Override
    public void init() throws ServletException {
        this.cartService = new CartServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = getAuthenticatedUser(request);
        if (user == null) {
            redirectToLogin(request, response, request.getContextPath() + "/cart");
            return;
        }

        String path = request.getServletPath();
        if ("/cart".equals(path)) {
            showCart(request, response, user);
        } else {
            response.sendRedirect(request.getContextPath() + "/cart");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = getAuthenticatedUser(request);
        if (user == null) {
            String referer = request.getHeader("Referer");
            String safeRedirect = (referer != null && referer.contains("/product")) ? referer : request.getContextPath() + "/cart";
            redirectToLogin(request, response, safeRedirect);
            return;
        }

        String path = request.getServletPath();
        switch (path) {
            case "/cart/add" -> handleAddToCart(request, response, user);
            case "/cart/update" -> handleUpdateQuantity(request, response, user);
            case "/cart/remove" -> handleRemoveItem(request, response, user);
            case "/cart/clear" -> handleClearCart(request, response, user);
            default -> response.sendRedirect(request.getContextPath() + "/cart");
        }
    }

    private void showCart(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        Cart cart = cartService.getCartForUser(user.getId());
        HttpSession session = request.getSession();
        session.setAttribute("cartItemCount", cart != null ? cart.getTotalQuantity() : 0);

        transferFlashMessages(request, session);
        request.setAttribute("cart", cart);
        request.getRequestDispatcher("/WEB-INF/views/cart/cart.jsp").forward(request, response);
    }

    private void handleAddToCart(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        HttpSession session = request.getSession();
        String variantIdParam = request.getParameter("variantId");
        String quantityParam = request.getParameter("quantity");

        if (variantIdParam == null || variantIdParam.isBlank()) {
            session.setAttribute("flashError", "Please select a valid product variant before adding to cart.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        Long variantId;
        int quantity = 1;
        try {
            variantId = Long.parseLong(variantIdParam.trim());
            if (quantityParam != null && !quantityParam.isBlank()) {
                quantity = Integer.parseInt(quantityParam.trim());
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Invalid variant or quantity specified.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        if (quantity < 1) {
            session.setAttribute("flashError", "Quantity must be at least 1.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        CartOperationResult result = cartService.addToCart(user.getId(), variantId, quantity);
        if (result.isSuccess()) {
            session.setAttribute("flashSuccess", result.getMessage());
            if (result.getCart() != null) {
                session.setAttribute("cartItemCount", result.getCart().getTotalQuantity());
            }
        } else {
            session.setAttribute("flashError", result.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private void handleUpdateQuantity(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        HttpSession session = request.getSession();
        String cartItemIdParam = request.getParameter("cartItemId");
        String quantityParam = request.getParameter("quantity");

        Long cartItemId;
        int quantity;
        try {
            cartItemId = Long.parseLong(cartItemIdParam.trim());
            quantity = Integer.parseInt(quantityParam.trim());
        } catch (Exception e) {
            session.setAttribute("flashError", "Invalid update parameters.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        if (quantity < 1) {
            session.setAttribute("flashError", "Quantity must be at least 1. Click Remove to delete the item.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        CartOperationResult result = cartService.updateQuantity(user.getId(), cartItemId, quantity);
        if (result.isSuccess()) {
            session.setAttribute("flashSuccess", result.getMessage());
            if (result.getCart() != null) {
                session.setAttribute("cartItemCount", result.getCart().getTotalQuantity());
            }
        } else {
            session.setAttribute("flashError", result.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private void handleRemoveItem(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        HttpSession session = request.getSession();
        String cartItemIdParam = request.getParameter("cartItemId");

        Long cartItemId;
        try {
            cartItemId = Long.parseLong(cartItemIdParam.trim());
        } catch (Exception e) {
            session.setAttribute("flashError", "Invalid item to remove.");
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        CartOperationResult result = cartService.removeCartItem(user.getId(), cartItemId);
        if (result.isSuccess()) {
            session.setAttribute("flashSuccess", result.getMessage());
            if (result.getCart() != null) {
                session.setAttribute("cartItemCount", result.getCart().getTotalQuantity());
            }
        } else {
            session.setAttribute("flashError", result.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private void handleClearCart(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        HttpSession session = request.getSession();
        CartOperationResult result = cartService.clearCart(user.getId());
        session.setAttribute("flashSuccess", result.getMessage());
        session.setAttribute("cartItemCount", 0);

        response.sendRedirect(request.getContextPath() + "/cart");
    }

    private User getAuthenticatedUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute("loggedInUser");
    }

    private void redirectToLogin(HttpServletRequest request, HttpServletResponse response, String targetUrl)
            throws IOException {
        String encoded = URLEncoder.encode(targetUrl, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/auth/login?redirect=" + encoded);
    }

    private void transferFlashMessages(HttpServletRequest request, HttpSession session) {
        if (session == null) return;

        Object success = session.getAttribute("flashSuccess");
        if (success != null) {
            request.setAttribute("successMessage", success);
            session.removeAttribute("flashSuccess");
        }

        Object error = session.getAttribute("flashError");
        if (error != null) {
            request.setAttribute("errorMessage", error);
            session.removeAttribute("flashError");
        }
    }
}
