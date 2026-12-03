package com.shopfusion.service.impl;

import com.shopfusion.dao.HomeDAO;
import com.shopfusion.dao.impl.HomeDAOImpl;
import com.shopfusion.model.Banner;
import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Collection;
import com.shopfusion.model.Product;
import com.shopfusion.service.HomeService;

import java.util.List;

public class HomeServiceImpl implements HomeService {

    private final HomeDAO homeDAO;

    public HomeServiceImpl() {
        this.homeDAO = new HomeDAOImpl();
    }

    @Override
    public List<Banner> getActiveBanners() {
        return homeDAO.getActiveBanners();
    }

    @Override
    public List<Banner> getPromotionalBanners() {
        return homeDAO.getPromotionalBanners();
    }

    @Override
    public List<Category> getFeaturedCategories() {
        return homeDAO.getFeaturedCategories();
    }

    @Override
    public List<Category> getPopularCategories() {
        return homeDAO.getPopularCategories();
    }

    @Override
    public List<Collection> getFeaturedCollections() {
        return homeDAO.getFeaturedCollections();
    }

    @Override
    public List<Collection> getSeasonalCollections() {
        return homeDAO.getSeasonalCollections();
    }

    @Override
    public List<Product> getFeaturedProducts() {
        return homeDAO.getFeaturedProducts();
    }

    @Override
    public List<Product> getTrendingProducts() {
        return homeDAO.getTrendingProducts();
    }

    @Override
    public List<Product> getNewArrivals() {
        return homeDAO.getNewArrivals();
    }

    @Override
    public List<Product> getBestSellingProducts() {
        return homeDAO.getBestSellingProducts();
    }

    @Override
    public List<Product> getSaleProducts() {
        return homeDAO.getSaleProducts();
    }

    @Override
    public List<Product> getFlashSaleProducts() {
        return homeDAO.getFlashSaleProducts();
    }

    @Override
    public List<Product> getDealProducts() {
        return homeDAO.getDealProducts();
    }

    @Override
    public List<Brand> getTopBrands() {
        return homeDAO.getTopBrands();
    }
}
