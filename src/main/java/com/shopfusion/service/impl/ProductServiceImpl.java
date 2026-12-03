package com.shopfusion.service.impl;

import com.shopfusion.dao.ProductDAO;
import com.shopfusion.dao.impl.ProductDAOImpl;
import com.shopfusion.model.Product;
import com.shopfusion.service.ProductService;

import java.util.List;

public class ProductServiceImpl implements ProductService {

    private final ProductDAO productDAO;

    public ProductServiceImpl() {
        productDAO = new ProductDAOImpl();
    }

    @Override
    public List<Product> getAllProducts() {
        return productDAO.getAllProducts();
    }

    @Override
    public Product getProductById(Long productId) {
        return productDAO.getProductById(productId);
    }

    @Override
    public List<Product> getProductsByCategory(String categorySlug) {
        return productDAO.getProductsByCategory(categorySlug);
    }

    @Override
    public List<Product> getProductsByBrand(Long brandId) {
        return productDAO.getProductsByBrand(brandId);
    }

    @Override
    public List<Product> searchProducts(String keyword) {
        return productDAO.searchProducts(keyword);
    }

    @Override
    public List<Product> getFeaturedProducts() {
        return productDAO.getFeaturedProducts();
    }

    @Override
    public List<Product> getTrendingProducts() {
        return productDAO.getTrendingProducts();
    }

    @Override
    public List<Product> getNewArrivals() {
        return productDAO.getNewArrivals();
    }

    @Override
    public List<Product> getBestSellingProducts() {
        return productDAO.getBestSellingProducts();
    }

    @Override
    public List<Product> getSaleProducts() {
        return productDAO.getSaleProducts();
    }

    @Override
    public Product getProductDetailsById(Long productId) {
        if (productId == null || productId <= 0) {
            return null;
        }
        return productDAO.getProductDetailsById(productId);
    }
}
