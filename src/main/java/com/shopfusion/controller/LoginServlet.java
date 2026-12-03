package com.shopfusion.controller;

import com.shopfusion.model.User;
import com.shopfusion.service.AuthResult;
import com.shopfusion.service.CartService;
import com.shopfusion.service.UserService;
import com.shopfusion.service.WishlistService;
import com.shopfusion.service.impl.CartServiceImpl;
import com.shopfusion.service.impl.UserServiceImpl;
import com.shopfusion.service.impl.WishlistServiceImpl;
import com.shopfusion.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/auth/login")
public class LoginServlet extends HttpServlet {

    private UserService userService;
    private CartService cartService;
    private WishlistService wishlistService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserServiceImpl();
        this.cartService = new CartServiceImpl();
        this.wishlistService = new WishlistServiceImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // If already logged in, redirect to home
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loggedInUser") != null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        String redirect = request.getParameter("redirect");
        if (redirect != null && !redirect.isBlank()) {
            request.setAttribute("redirect", redirect.trim());
        }

        if ("true".equalsIgnoreCase(request.getParameter("loggedOut"))) {
            request.setAttribute("infoMessage", "You have been logged out successfully.");
        } else if ("true".equalsIgnoreCase(request.getParameter("registered"))) {
            request.setAttribute("successMessage", "Account created successfully! Please sign in with your credentials.");
        } else if ("true".equalsIgnoreCase(request.getParameter("sessionExpired"))) {
            request.setAttribute("infoMessage", "Your session has expired. Please sign in again.");
        }

        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String redirect = request.getParameter("redirect");

        AuthResult authResult = userService.login(email, password);

        if (!authResult.isSuccess()) {
            request.setAttribute("errorMessage", authResult.getMessage());
            request.setAttribute("email", email);
            request.setAttribute("redirect", redirect);
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        // Login successful: secure session rotation to prevent session fixation
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession = request.getSession(true);
        User user = authResult.getUser();
        newSession.setAttribute("loggedInUser", user);
        newSession.setAttribute("userId", user.getId());
        newSession.setAttribute("userName", user.getName());
        newSession.setAttribute("userEmail", user.getEmail());
        newSession.setAttribute("userRole", user.getRole());
        newSession.setAttribute("cartItemCount", cartService.getCartItemCount(user.getId()));
        newSession.setAttribute("wishlistItemCount", wishlistService.getWishlistCount(user.getId()));
        CsrfUtil.getOrCreateToken(newSession);

        String destination;
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            if (redirect != null && redirect.contains("/admin/")) {
                destination = resolveSafeRedirect(request, redirect);
            } else {
                destination = request.getContextPath() + "/admin/dashboard";
            }
        } else {
            destination = resolveSafeRedirect(request, redirect);
        }
        response.sendRedirect(destination);
    }

    private String resolveSafeRedirect(HttpServletRequest request, String redirectParam) {
        String contextPath = request.getContextPath();
        String defaultFallback = contextPath + "/home";

        if (redirectParam == null || redirectParam.isBlank()) {
            return defaultFallback;
        }

        String target = redirectParam.trim();

        // Guard against open redirect attacks
        if (target.startsWith("//") || target.startsWith("\\")
                || target.contains("://")
                || target.toLowerCase().startsWith("javascript:")
                || target.toLowerCase().startsWith("data:")) {
            return defaultFallback;
        }

        if (target.startsWith(contextPath + "/") || target.equals(contextPath)) {
            return target;
        }

        if (target.startsWith("/")) {
            return contextPath + target;
        }

        return defaultFallback;
    }
}
