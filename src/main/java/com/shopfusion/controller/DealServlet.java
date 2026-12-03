package com.shopfusion.controller;

import com.shopfusion.dao.HomeDAO;
import com.shopfusion.dao.impl.HomeDAOImpl;
import com.shopfusion.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/deals")
public class DealServlet extends HttpServlet {

    private HomeDAO homeDAO;

    @Override
    public void init() throws ServletException {
        this.homeDAO = new HomeDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Product> dealProducts = homeDAO.getDealProducts();
        if (dealProducts == null || dealProducts.isEmpty()) {
            dealProducts = homeDAO.getSaleProducts();
        }
        request.setAttribute("dealProducts", dealProducts);
        request.getRequestDispatcher("/WEB-INF/views/deal/deals.jsp").forward(request, response);
    }
}
