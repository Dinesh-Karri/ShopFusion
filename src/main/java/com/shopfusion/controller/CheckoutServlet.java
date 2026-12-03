package com.shopfusion.controller;

import com.shopfusion.model.Cart;
import com.shopfusion.model.Order;
import com.shopfusion.model.User;
import com.shopfusion.model.UserAddress;
import com.shopfusion.service.CartService;
import com.shopfusion.service.CheckoutResult;
import com.shopfusion.service.CheckoutService;
import com.shopfusion.service.impl.CartServiceImpl;
import com.shopfusion.service.impl.CheckoutServiceImpl;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.shopfusion.dao.OrderDAO;
import com.shopfusion.dao.impl.OrderDAOImpl;

@WebServlet(urlPatterns = {"/checkout", "/checkout/place-order", "/checkout/address", "/order/success"})
public class CheckoutServlet extends HttpServlet {

    private CheckoutService checkoutService;
    private CartService cartService;
    private OrderDAO orderDAO;

    @Override
    public void init() throws ServletException {
        this.checkoutService = new CheckoutServiceImpl();
        this.cartService = new CartServiceImpl();
        this.orderDAO = new OrderDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = getAuthenticatedUser(request);
        if (user == null) {
            String target = request.getRequestURI() + (request.getQueryString() != null ? "?" + request.getQueryString() : "");
            redirectToLogin(request, response, target);
            return;
        }

        String path = request.getServletPath();
        if ("/order/success".equals(path)) {
            showOrderConfirmation(request, response, user);
        } else {
            showCheckoutPage(request, response, user);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User user = getAuthenticatedUser(request);
        if (user == null) {
            redirectToLogin(request, response, request.getContextPath() + "/checkout");
            return;
        }

        String path = request.getServletPath();
        if ("/checkout/place-order".equals(path)) {
            handlePlaceOrder(request, response, user);
        } else if ("/checkout/address".equals(path)) {
            handleCreateAddress(request, response, user);
        } else {
            response.sendRedirect(request.getContextPath() + "/checkout");
        }
    }

    private void showCheckoutPage(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        Cart cart = cartService.getCartForUser(user.getId());
        List<UserAddress> addresses = checkoutService.getUserAddresses(user.getId());

        // Support loading an existing order for payment retry / checkout
        String orderIdParam = request.getParameter("orderId");
        if (orderIdParam != null && !orderIdParam.isBlank()) {
            try {
                Long orderId = Long.parseLong(orderIdParam.trim());
                Order order = orderDAO.findOrderById(orderId, user.getId());
                if (order != null) {
                    order.setItems(orderDAO.findOrderItemsWithDetails(order.getId()));
                    order.setShippingAddress(orderDAO.findOrderAddress(order.getId()));
                    request.setAttribute("order", order);
                }
            } catch (NumberFormatException ignored) {
            }
        }

        transferFlashMessages(request, session);
        request.setAttribute("cart", cart);
        request.setAttribute("addresses", addresses);

        request.getRequestDispatcher("/WEB-INF/views/checkout/checkout.jsp").forward(request, response);
    }

    private void handlePlaceOrder(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        HttpSession session = request.getSession();
        String addressIdParam = request.getParameter("addressId");

        String isAjax = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        boolean isJsonRequest = "XMLHttpRequest".equalsIgnoreCase(isAjax)
                || (accept != null && accept.contains("application/json"));

        Long addressId = null;
        UserAddress newAddress = null;

        if (addressIdParam == null || "new".equalsIgnoreCase(addressIdParam.trim())) {
            newAddress = buildAddressFromRequest(request, user.getId());
        } else {
            try {
                addressId = Long.parseLong(addressIdParam.trim());
            } catch (NumberFormatException e) {
                if (isJsonRequest) {
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    response.getWriter().write("{\"success\":false,\"message\":\"Invalid shipping address selection.\"}");
                    return;
                }
                session.setAttribute("flashError", "Invalid shipping address selection.");
                response.sendRedirect(request.getContextPath() + "/checkout");
                return;
            }
        }

        CheckoutResult result = checkoutService.placeOrder(user.getId(), addressId, newAddress);

        if (result.isSuccess()) {
            session.setAttribute("cartItemCount", 0);
            if (isJsonRequest) {
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write("{\"success\":true,\"orderId\":" + result.getOrder().getId() +
                        ",\"orderNumber\":\"" + result.getOrder().getOrderNumber() + "\"}");
                return;
            }
            String target = request.getContextPath() + "/order/success?orderNumber=" +
                    URLEncoder.encode(result.getOrder().getOrderNumber(), StandardCharsets.UTF_8);
            response.sendRedirect(target);
        } else {
            if (isJsonRequest) {
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                String safeMsg = result.getMessage() != null ? result.getMessage().replace("\"", "\\\"") : "Failed to place order";
                response.getWriter().write("{\"success\":false,\"message\":\"" + safeMsg + "\"}");
                return;
            }
            session.setAttribute("flashError", result.getMessage());
            response.sendRedirect(request.getContextPath() + "/checkout");
        }
    }

    private void handleCreateAddress(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {

        HttpSession session = request.getSession();
        UserAddress addr = buildAddressFromRequest(request, user.getId());

        UserAddress saved = checkoutService.saveUserAddress(addr);
        if (saved != null) {
            session.setAttribute("flashSuccess", "Shipping address saved successfully.");
        } else {
            session.setAttribute("flashError", "Failed to save address. Please verify your entries.");
        }

        response.sendRedirect(request.getContextPath() + "/checkout");
    }

    private void showOrderConfirmation(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        String orderNumber = request.getParameter("orderNumber");
        if (orderNumber == null || orderNumber.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        Order order = checkoutService.getOrderConfirmation(orderNumber.trim(), user.getId());
        if (order == null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        request.setAttribute("order", order);
        request.getRequestDispatcher("/WEB-INF/views/checkout/order-success.jsp").forward(request, response);
    }

    private UserAddress buildAddressFromRequest(HttpServletRequest request, Long userId) {
        UserAddress a = new UserAddress();
        a.setUserId(userId);
        a.setFullName(request.getParameter("fullName"));
        a.setPhone(request.getParameter("phone"));
        a.setAddressLine1(request.getParameter("addressLine1"));
        a.setAddressLine2(request.getParameter("addressLine2"));
        a.setCity(request.getParameter("city"));
        a.setState(request.getParameter("state"));
        a.setPincode(request.getParameter("pincode"));
        a.setCountry(request.getParameter("country") != null ? request.getParameter("country") : "India");
        a.setAddressType(request.getParameter("addressType") != null ? request.getParameter("addressType") : "HOME");
        a.setDefault("true".equalsIgnoreCase(request.getParameter("isDefault")));
        return a;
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
