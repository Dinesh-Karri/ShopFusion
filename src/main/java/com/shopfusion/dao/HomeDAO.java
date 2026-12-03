package com.shopfusion.dao;

import com.shopfusion.model.Banner;
import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Collection;
import com.shopfusion.model.Product;

import java.util.List;

public interface HomeDAO {

    // =========================
    // HERO & PROMOTIONAL BANNERS
    // =========================

    List<Banner> getActiveBanners();

    List<Banner> getPromotionalBanners();


    // =========================
    // CATEGORIES
    // =========================

    List<Category> getFeaturedCategories();

    List<Category> getPopularCategories();


    // =========================
    // COLLECTIONS
    // =========================

    List<Collection> getFeaturedCollections();

    List<Collection> getSeasonalCollections();


    // =========================
    // PRODUCTS
    // =========================

    List<Product> getFeaturedProducts();

    List<Product> getTrendingProducts();

    List<Product> getNewArrivals();

    List<Product> getBestSellingProducts();

    List<Product> getSaleProducts();


    // =========================
    // DEALS
    // =========================

    List<Product> getFlashSaleProducts();

    List<Product> getDealProducts();


    // =========================
    // BRANDS
    // =========================

    List<Brand> getTopBrands();

}
