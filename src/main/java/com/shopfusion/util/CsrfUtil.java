package com.shopfusion.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utility class for CSRF (Cross-Site Request Forgery) token management.
 *
 * Generates cryptographically secure random tokens bound to the user's session.
 * Uses 32-byte SecureRandom encoded as URL-safe Base64.
 *
 * SECURITY POLICY:
 * - Tokens are strictly tied to HttpSession.
 * - Tokens are validated with constant-time comparison (MessageDigest.isEqual).
 * - Tokens are NEVER placed in URLs or localStorage.
 * - AJAX requests transmit the token via the X-CSRF-Token header.
 * - Form submissions transmit the token via a hidden input field.
 */
public final class CsrfUtil {

    public static final String SESSION_CSRF_TOKEN = "csrfToken";
    public static final String HEADER_CSRF_TOKEN = "X-CSRF-Token";
    public static final String PARAM_CSRF_TOKEN = "_csrf";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int TOKEN_BYTES = 32;

    private CsrfUtil() {
        // Prevent instantiation
    }

    /**
     * Retrieves the existing CSRF token from the session, or generates a new one
     * if none exists. The token is then stored in the session for subsequent requests.
     *
     * @param session Current HTTP session (must not be null)
     * @return CSRF token string (URL-safe Base64, 44 chars)
     */
    public static String getOrCreateToken(HttpSession session) {
        if (session == null) {
            throw new IllegalArgumentException("Session is required for CSRF token management.");
        }

        String token = (String) session.getAttribute(SESSION_CSRF_TOKEN);
        if (token == null || token.isBlank()) {
            token = generateToken();
            session.setAttribute(SESSION_CSRF_TOKEN, token);
        }
        return token;
    }

    /**
     * Validates the submitted CSRF token against the session-stored token.
     *
     * Checks the X-CSRF-Token header first (for AJAX requests),
     * then falls back to the _csrf form parameter.
     *
     * Uses constant-time comparison to prevent timing attacks.
     *
     * @param request HTTP request containing the submitted token
     * @return true if the submitted token matches the session token
     */
    public static boolean isValidToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }

        String sessionToken = (String) session.getAttribute(SESSION_CSRF_TOKEN);
        if (sessionToken == null || sessionToken.isBlank()) {
            return false;
        }

        // Check header first (AJAX requests)
        String submittedToken = request.getHeader(HEADER_CSRF_TOKEN);
        if (submittedToken == null || submittedToken.isBlank()) {
            // Fallback to form parameter
            submittedToken = request.getParameter(PARAM_CSRF_TOKEN);
        }

        if (submittedToken == null || submittedToken.isBlank()) {
            return false;
        }

        // Constant-time comparison
        return java.security.MessageDigest.isEqual(
                sessionToken.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                submittedToken.trim().getBytes(java.nio.charset.StandardCharsets.UTF_8)
        );
    }

    /**
     * Generates a new cryptographically secure random token.
     *
     * @return URL-safe Base64 encoded token string
     */
    private static String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
