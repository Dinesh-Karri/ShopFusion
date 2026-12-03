package com.shopfusion.controller;

import com.shopfusion.model.User;
import com.shopfusion.service.AuthResult;
import com.shopfusion.service.CartService;
import com.shopfusion.service.UserService;
import com.shopfusion.service.WishlistService;
import com.shopfusion.service.impl.CartServiceImpl;
import com.shopfusion.service.impl.UserServiceImpl;
import com.shopfusion.service.impl.WishlistServiceImpl;
import com.shopfusion.util.GoogleAuthConfig;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@WebServlet(name = "GoogleAuthServlet", urlPatterns = {"/auth/google", "/auth/google/callback"})
public class GoogleAuthServlet extends HttpServlet {

    private static final String SESSION_STATE_KEY = "sfGoogleOAuthState";
    private static final String SESSION_REDIRECT_KEY = "sfGoogleRedirect";

    private static final Pattern JSON_ACCESS_TOKEN = Pattern.compile("\"access_token\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern JSON_EMAIL = Pattern.compile("\"email\"\\s*:\\s*\"([^\"]+)\"");
    private static final Pattern JSON_NAME = Pattern.compile("\"name\"\\s*:\\s*\"([^\"]+)\"");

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

        String servletPath = request.getServletPath();
        if ("/auth/google/callback".equals(servletPath)) {
            handleOAuthCodeCallback(request, response);
            return;
        }

        HttpSession existingSession = request.getSession(false);
        if (existingSession != null && existingSession.getAttribute("loggedInUser") != null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        HttpSession session = request.getSession(true);
        String state = generateStateToken();
        session.setAttribute(SESSION_STATE_KEY, state);

        String redirect = request.getParameter("redirect");
        if (redirect != null && !redirect.isBlank()) {
            session.setAttribute(SESSION_REDIRECT_KEY, redirect.trim());
        } else {
            session.removeAttribute(SESSION_REDIRECT_KEY);
        }

        if (GoogleAuthConfig.isOAuthConfigured()) {
            String callbackUrl = buildCallbackUrl(request);
            String authUrl = "https://accounts.google.com/o/oauth2/v2/auth"
                    + "?client_id=" + urlEncode(GoogleAuthConfig.getClientId())
                    + "&redirect_uri=" + urlEncode(callbackUrl)
                    + "&response_type=code"
                    + "&scope=" + urlEncode("openid email profile")
                    + "&state=" + urlEncode(state)
                    + "&prompt=select_account";
            response.sendRedirect(authUrl);
            return;
        }

        request.setAttribute("oauthState", state);
        request.setAttribute("redirect", redirect);
        request.getRequestDispatcher("/WEB-INF/views/auth/google-oauth.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        if (!"/auth/google/callback".equals(request.getServletPath())) {
            response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }

        HttpSession session = request.getSession(false);
        String expectedState = (session != null) ? (String) session.getAttribute(SESSION_STATE_KEY) : null;
        String receivedState = request.getParameter("state");

        if (!isValidState(expectedState, receivedState)) {
            request.setAttribute("errorMessage", "Google Sign-In session expired. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        String email = request.getParameter("email");
        String name = request.getParameter("name");
        String redirect = request.getParameter("redirect");
        if ((redirect == null || redirect.isBlank()) && session != null) {
            redirect = (String) session.getAttribute(SESSION_REDIRECT_KEY);
        }

        AuthResult authResult = userService.loginWithGoogle(email, name);
        if (!authResult.isSuccess()) {
            String freshState = generateStateToken();
            session.setAttribute(SESSION_STATE_KEY, freshState);
            request.setAttribute("oauthState", freshState);
            request.setAttribute("redirect", redirect);
            request.setAttribute("email", email);
            request.setAttribute("name", name);
            request.setAttribute("errorMessage", authResult.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/auth/google-oauth.jsp").forward(request, response);
            return;
        }

        completeLoginAndRedirect(request, response, authResult.getUser(), redirect);
    }

    private void handleOAuthCodeCallback(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String error = request.getParameter("error");
        if (error != null && !error.isBlank()) {
            request.setAttribute("errorMessage", "Google Sign-In was cancelled or denied.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        String expectedState = (session != null) ? (String) session.getAttribute(SESSION_STATE_KEY) : null;
        String receivedState = request.getParameter("state");
        String code = request.getParameter("code");

        if (!isValidState(expectedState, receivedState) || code == null || code.isBlank() || !GoogleAuthConfig.isOAuthConfigured()) {
            request.setAttribute("errorMessage", "Unable to verify Google Sign-In state. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
            return;
        }

        String redirect = (String) session.getAttribute(SESSION_REDIRECT_KEY);

        try {
            HttpClient httpClient = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

            String tokenBody = "code=" + urlEncode(code)
                    + "&client_id=" + urlEncode(GoogleAuthConfig.getClientId())
                    + "&client_secret=" + urlEncode(GoogleAuthConfig.getClientSecret())
                    + "&redirect_uri=" + urlEncode(buildCallbackUrl(request))
                    + "&grant_type=authorization_code";

            HttpRequest tokenReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://oauth2.googleapis.com/token"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(tokenBody))
                    .build();

            HttpResponse<String> tokenResp = httpClient.send(tokenReq, HttpResponse.BodyHandlers.ofString());
            if (tokenResp.statusCode() < 200 || tokenResp.statusCode() >= 300) {
                request.setAttribute("errorMessage", "Failed to verify Google authorization code. Please try again.");
                request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
                return;
            }

            String accessToken = extractJsonString(tokenResp.body(), JSON_ACCESS_TOKEN);
            if (accessToken == null || accessToken.isBlank()) {
                request.setAttribute("errorMessage", "Google did not return an access token.");
                request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
                return;
            }

            HttpRequest userInfoReq = HttpRequest.newBuilder()
                    .uri(URI.create("https://openidconnect.googleapis.com/v1/userinfo"))
                    .timeout(Duration.ofSeconds(15))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();

            HttpResponse<String> userInfoResp = httpClient.send(userInfoReq, HttpResponse.BodyHandlers.ofString());
            if (userInfoResp.statusCode() < 200 || userInfoResp.statusCode() >= 300) {
                request.setAttribute("errorMessage", "Failed to fetch Google account profile.");
                request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
                return;
            }

            String email = extractJsonString(userInfoResp.body(), JSON_EMAIL);
            String name = extractJsonString(userInfoResp.body(), JSON_NAME);

            AuthResult authResult = userService.loginWithGoogle(email, name);
            if (!authResult.isSuccess()) {
                request.setAttribute("errorMessage", authResult.getMessage());
                request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
                return;
            }

            completeLoginAndRedirect(request, response, authResult.getUser(), redirect);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            request.setAttribute("errorMessage", "Google Sign-In was interrupted. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Unable to reach Google authentication servers. Please try again.");
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        }
    }

    private void completeLoginAndRedirect(HttpServletRequest request, HttpServletResponse response,
                                          User user, String redirect) throws IOException {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        HttpSession newSession = request.getSession(true);
        newSession.setAttribute("loggedInUser", user);
        newSession.setAttribute("userId", user.getId());
        newSession.setAttribute("userName", user.getName());
        newSession.setAttribute("userEmail", user.getEmail());
        newSession.setAttribute("userRole", user.getRole());
        newSession.setAttribute("cartItemCount", cartService.getCartItemCount(user.getId()));
        newSession.setAttribute("wishlistItemCount", wishlistService.getWishlistCount(user.getId()));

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

    private String buildCallbackUrl(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        StringBuilder url = new StringBuilder();
        url.append(scheme).append("://").append(serverName);
        if (("http".equalsIgnoreCase(scheme) && serverPort != 80)
                || ("https".equalsIgnoreCase(scheme) && serverPort != 443)) {
            url.append(":").append(serverPort);
        }
        url.append(request.getContextPath()).append("/auth/google/callback");
        return url.toString();
    }

    private String generateStateToken() {
        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private boolean isValidState(String expected, String received) {
        if (expected == null || received == null || expected.isBlank() || received.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                received.getBytes(StandardCharsets.UTF_8)
        );
    }

    private String resolveSafeRedirect(HttpServletRequest request, String redirectParam) {
        String contextPath = request.getContextPath();
        String defaultFallback = contextPath + "/home";

        if (redirectParam == null || redirectParam.isBlank()) {
            return defaultFallback;
        }

        String target = redirectParam.trim();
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

    private String extractJsonString(String json, Pattern pattern) {
        if (json == null) return null;
        Matcher m = pattern.matcher(json);
        if (m.find()) {
            return m.group(1);
        }
        return null;
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value != null ? value : "", StandardCharsets.UTF_8);
    }
}
