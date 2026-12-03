package com.shopfusion.filter;

import com.shopfusion.model.User;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Security filter enforcing administrative authorization on all /admin/* endpoints.
 *
 * Enforces:
 * 1. Authenticated session required (unauthenticated -> 401 or redirect to login).
 * 2. Role = ADMIN required on session-stored user (non-admin -> HTTP 403 Forbidden).
 */
@WebFilter(urlPatterns = {"/admin", "/admin/*"})
public class AdminFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        HttpSession session = httpRequest.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("loggedInUser") : null;

        // 1. Unauthenticated check
        if (user == null || user.getId() == null) {
            if (isAjaxOrPost(httpRequest)) {
                httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.getWriter().write("{\"success\":false,\"message\":\"Authentication required. Please sign in as administrator.\"}");
            } else {
                String requestURI = httpRequest.getRequestURI();
                String queryString = httpRequest.getQueryString();
                String target = requestURI + (queryString != null ? "?" + queryString : "");
                String encodedTarget = URLEncoder.encode(target, StandardCharsets.UTF_8);
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/auth/login?redirect=" + encodedTarget);
            }
            return;
        }

        // 2. Authorization check: must have ADMIN role
        if (!user.isAdmin()) {
            if (isAjaxOrPost(httpRequest)) {
                httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);
                httpResponse.setContentType("application/json;charset=UTF-8");
                httpResponse.getWriter().write("{\"success\":false,\"message\":\"Access denied. Administrator privileges required.\"}");
            } else {
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/home?error=admin_access_denied");
            }
            return;
        }

        // User is authenticated administrator -> proceed
        chain.doFilter(request, response);
    }

    private boolean isAjaxOrPost(HttpServletRequest request) {
        String method = request.getMethod();
        if ("POST".equalsIgnoreCase(method)) {
            return true;
        }
        String requestedWith = request.getHeader("X-Requested-With");
        if ("XMLHttpRequest".equalsIgnoreCase(requestedWith)) {
            return true;
        }
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("application/json");
    }
}
