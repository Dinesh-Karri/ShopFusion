package com.shopfusion.dao;

import com.shopfusion.model.Product;

import java.util.List;

public interface ProductDAO {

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

    List<com.shopfusion.model.ProductImage> getProductImages(Long productId);

    List<com.shopfusion.model.ProductVariant> getProductVariants(Long productId);
}
