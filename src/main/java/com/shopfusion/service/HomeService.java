package com.shopfusion.service;

import com.shopfusion.model.Banner;
import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Collection;
import com.shopfusion.model.Product;

import java.util.List;

public interface HomeService {

    List<Banner> getActiveBanners();

    List<Banner> getPromotionalBanners();

    List<Category> getFeaturedCategories();

    List<Category> getPopularCategories();

    List<Collection> getFeaturedCollections();

    List<Collection> getSeasonalCollections();

    List<Product> getFeaturedProducts();

    List<Product> getTrendingProducts();

    List<Product> getNewArrivals();

    List<Product> getBestSellingProducts();

    List<Product> getSaleProducts();

    List<Product> getFlashSaleProducts();

    List<Product> getDealProducts();

    List<Brand> getTopBrands();
}
