package com.shopfusion.filter;

import com.shopfusion.util.CsrfUtil;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * CSRF Protection Filter for ShopFusion state-changing endpoints.
 *
 * This filter enforces CSRF token validation on all POST requests to
 * protected payment and checkout endpoints.
 *
 * PROTECTED ENDPOINTS:
 * - POST /checkout/place-order
 * - POST /payment/create-order
 * - POST /payment/verify
 * - POST /order/cancel
 * - POST /orders/cancel
 *
 * EXCLUDED ENDPOINTS:
 * - POST /payment/webhook (authenticated by webhook signature, not session)
 *
 * TOKEN DELIVERY:
 * - AJAX requests: X-CSRF-Token header
 * - Form submissions: Hidden input field named _csrf
 *
 * TOKEN LIFECYCLE:
 * - Generated via CsrfUtil when the session is created or when first needed
 * - Bound to HttpSession
 * - Validated with constant-time comparison
 */
@WebFilter(urlPatterns = {"/checkout/*", "/payment/*", "/order/*", "/orders/*", "/review/*", "/reviews/*", "/admin/*", "/wishlist", "/wishlist/*"})
public class CsrfFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String method = httpRequest.getMethod();
        String path = httpRequest.getServletPath();

        // Only enforce CSRF on POST requests
        if (!"POST".equalsIgnoreCase(method)) {
            // For GET requests, ensure the CSRF token exists in the session
            // so JSP pages can render it
            ensureCsrfToken(httpRequest);
            chain.doFilter(request, response);
            return;
        }

        // EXCLUDE webhook endpoint — authenticated by webhook signature, not user session
        if ("/payment/webhook".equals(path)) {
            chain.doFilter(request, response);
            return;
        }

        // ENFORCE CSRF validation on protected POST endpoints
        if (!CsrfUtil.isValidToken(httpRequest)) {
            httpResponse.setContentType("application/json");
            httpResponse.setCharacterEncoding("UTF-8");
            httpResponse.setStatus(HttpServletResponse.SC_FORBIDDEN);

            PrintWriter writer = httpResponse.getWriter();
            writer.write("{\"success\":false,\"message\":\"CSRF token validation failed. Please refresh the page and try again.\"}");
            writer.flush();
            return;
        }

        chain.doFilter(request, response);
    }

    /**
     * Ensures a CSRF token is generated and stored in the session for GET requests.
     * This allows JSP pages to access the token for rendering in forms/meta tags.
     */
    private void ensureCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }
    }
}
