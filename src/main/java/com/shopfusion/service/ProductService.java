package com.shopfusion.service;

import com.shopfusion.model.Product;

import java.util.List;

public interface ProductService {

    List<Product> getAllProducts();

    Product getProductById(Long productId);

    List<Product> getProductsByCategory(String categorySlug);

    List<Product> getProductsByBrand(Long brandId);

    List<Product> searchProducts(String keyword);

    List<Product> getFeaturedProducts();

    List<Product> getTrendingProducts();

    List<Product> getNewArrivals();

    List<Product> getBestSellingProducts();

    List<Product> getSaleProducts();

    Product getProductDetailsById(Long productId);
}
