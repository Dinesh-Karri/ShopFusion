package com.shopfusion.controller;

import com.shopfusion.model.User;
import com.shopfusion.service.AuthResult;
import com.shopfusion.service.UserService;
import com.shopfusion.service.impl.UserServiceImpl;
import com.shopfusion.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/auth/register")
public class RegisterServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init() throws ServletException {
        this.userService = new UserServiceImpl();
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

        request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        AuthResult authResult = userService.register(name, email, phone, password, confirmPassword);

        if (!authResult.isSuccess()) {
            request.setAttribute("errorMessage", authResult.getMessage());
            request.setAttribute("name", name);
            request.setAttribute("email", email);
            request.setAttribute("phone", phone);
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
            return;
        }

        // Automatic authentication upon successful registration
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
        newSession.setAttribute("cartItemCount", 0);
        newSession.setAttribute("wishlistItemCount", 0);
        CsrfUtil.getOrCreateToken(newSession);

        response.sendRedirect(request.getContextPath() + "/home?welcome=true");
    }
}
