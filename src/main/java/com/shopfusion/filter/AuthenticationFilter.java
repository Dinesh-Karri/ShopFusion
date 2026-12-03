package com.shopfusion.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebFilter(urlPatterns = {"/account/*", "/orders", "/orders/*", "/profile/*", "/checkout", "/checkout/*", "/order", "/order/*", "/cart", "/cart/*", "/reviews", "/reviews/*", "/my-reviews", "/wishlist"})
public class AuthenticationFilter implements Filter {


    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        boolean isAuthenticated = (session != null && session.getAttribute("loggedInUser") != null);

        if (isAuthenticated) {
            chain.doFilter(request, response);
            return;
        }

        // Preserve destination URL for post-login redirect
        String requestURI = httpRequest.getRequestURI();
        String queryString = httpRequest.getQueryString();
        String target = requestURI + (queryString != null ? "?" + queryString : "");
        String encodedTarget = URLEncoder.encode(target, StandardCharsets.UTF_8);

        httpResponse.sendRedirect(httpRequest.getContextPath() + "/auth/login?redirect=" + encodedTarget);
    }
}
