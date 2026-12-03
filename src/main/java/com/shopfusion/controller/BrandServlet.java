package com.shopfusion.controller;

import com.shopfusion.dao.HomeDAO;
import com.shopfusion.dao.impl.HomeDAOImpl;
import com.shopfusion.model.Brand;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/brands")
public class BrandServlet extends HttpServlet {

    private HomeDAO homeDAO;

    @Override
    public void init() throws ServletException {
        this.homeDAO = new HomeDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Brand> brands = homeDAO.getTopBrands();
        request.setAttribute("brands", brands);
        request.getRequestDispatcher("/WEB-INF/views/brand/brands.jsp").forward(request, response);
    }
}
