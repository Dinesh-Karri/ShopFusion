package com.shopfusion.controller;

import com.shopfusion.dao.HomeDAO;
import com.shopfusion.dao.impl.HomeDAOImpl;
import com.shopfusion.model.Collection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/collections")
public class CollectionServlet extends HttpServlet {

    private HomeDAO homeDAO;

    @Override
    public void init() throws ServletException {
        this.homeDAO = new HomeDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Collection> featuredCollections = homeDAO.getFeaturedCollections();
        List<Collection> seasonalCollections = homeDAO.getSeasonalCollections();
        request.setAttribute("featuredCollections", featuredCollections);
        request.setAttribute("seasonalCollections", seasonalCollections);
        request.getRequestDispatcher("/WEB-INF/views/collection/collections.jsp").forward(request, response);
    }
}
