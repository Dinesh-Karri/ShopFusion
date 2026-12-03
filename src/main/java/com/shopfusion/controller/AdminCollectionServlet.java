package com.shopfusion.controller;

import com.shopfusion.dao.HomeDAO;
import com.shopfusion.dao.impl.HomeDAOImpl;
import com.shopfusion.model.Collection;
import com.shopfusion.model.User;
import com.shopfusion.util.CsrfUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/collections")
public class AdminCollectionServlet extends HttpServlet {

    private HomeDAO homeDAO;

    public AdminCollectionServlet() {
    }

    public AdminCollectionServlet(HomeDAO homeDAO) {
        this.homeDAO = homeDAO;
    }

    @Override
    public void init() throws ServletException {
        if (this.homeDAO == null) {
            this.homeDAO = new HomeDAOImpl();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        User adminUser = getAuthenticatedAdmin(request);
        if (adminUser == null) {
            sendForbidden(response);
            return;
        }

        List<Collection> collections = homeDAO.getFeaturedCollections();
        request.setAttribute("collections", collections);

        HttpSession session = request.getSession(false);
        if (session != null) {
            CsrfUtil.getOrCreateToken(session);
        }

        request.getRequestDispatcher("/WEB-INF/views/admin/collections.jsp").forward(request, response);
    }

    private User getAuthenticatedAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null || !user.isAdmin()) return null;
        return user;
    }

    private void sendForbidden(HttpServletResponse response) throws IOException {
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Administrator privileges required.");
    }
}
