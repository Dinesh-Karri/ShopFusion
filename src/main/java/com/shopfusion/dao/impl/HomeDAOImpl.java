package com.shopfusion.dao.impl;

import com.shopfusion.dao.HomeDAO;
import com.shopfusion.model.Banner;
import com.shopfusion.model.Brand;
import com.shopfusion.model.Category;
import com.shopfusion.model.Collection;
import com.shopfusion.model.Product;
import com.shopfusion.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class HomeDAOImpl implements HomeDAO {

    // =========================================================
    // 1. ACTIVE BANNERS
    // =========================================================

    @Override
    public List<Banner> getActiveBanners() {

        List<Banner> banners = new ArrayList<>();

        String sql = """
                SELECT id, title, subtitle, image_url,
                       mobile_image_url, button_text, redirect_url,
                       display_order, start_date, end_date,
                       status, created_at, updated_at
                FROM banners
                WHERE status = 'ACTIVE'
                  AND (start_date IS NULL OR start_date <= NOW())
                  AND (end_date IS NULL OR end_date >= NOW())
                ORDER BY display_order ASC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                banners.add(mapBanner(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch active banners", e);
        }

        return banners;
    }


    // =========================================================
    // 2. PROMOTIONAL BANNERS
    // =========================================================

    @Override
    public List<Banner> getPromotionalBanners() {

        List<Banner> banners = new ArrayList<>();

        String sql = """
                SELECT id, title, subtitle, image_url,
                       mobile_image_url, button_text, redirect_url,
                       display_order, start_date, end_date,
                       status, created_at, updated_at
                FROM banners
                WHERE status = 'ACTIVE'
                  AND (start_date IS NULL OR start_date <= NOW())
                  AND (end_date IS NULL OR end_date >= NOW())
                ORDER BY display_order ASC
                LIMIT 6
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                banners.add(mapBanner(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch promotional banners", e);
        }

        return banners;
    }


    // =========================================================
    // 3. FEATURED CATEGORIES
    // =========================================================

    @Override
    public List<Category> getFeaturedCategories() {

        List<Category> categories = new ArrayList<>();

        String sql = """
                SELECT id, name, slug, parent_id,
                       description, image_url, status,
                       created_at, updated_at
                FROM categories
                WHERE status = 'ACTIVE'
                  AND parent_id IS NULL
                ORDER BY id ASC
                LIMIT 8
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapCategory(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch featured categories", e);
        }

        return categories;
    }


    // =========================================================
    // 4. POPULAR CATEGORIES
    // =========================================================

    @Override
    public List<Category> getPopularCategories() {

        List<Category> categories = new ArrayList<>();

        String sql = """
                SELECT c.id, c.name, c.slug, c.parent_id,
                       c.description, c.image_url, c.status,
                       c.created_at, c.updated_at
                FROM categories c
                LEFT JOIN products p
                       ON p.category_id = c.id
                      AND p.status = 'ACTIVE'
                WHERE c.status = 'ACTIVE'
                GROUP BY c.id, c.name, c.slug, c.parent_id,
                         c.description, c.image_url, c.status,
                         c.created_at, c.updated_at
                ORDER BY COUNT(p.id) DESC
                LIMIT 8
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapCategory(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch popular categories", e);
        }

        return categories;
    }


    // =========================================================
    // 5. FEATURED COLLECTIONS
    // =========================================================

    @Override
    public List<Collection> getFeaturedCollections() {

        List<Collection> collections = new ArrayList<>();

        String sql = """
                SELECT id, name, description, banner_image,
                       status, created_at, updated_at
                FROM collections
                WHERE status = 'ACTIVE'
                ORDER BY created_at DESC
                LIMIT 6
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                collections.add(mapCollection(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch featured collections", e);
        }

        return collections;
    }


    // =========================================================
    // 6. SEASONAL COLLECTIONS
    // =========================================================

    @Override
    public List<Collection> getSeasonalCollections() {

        List<Collection> collections = new ArrayList<>();

        String sql = """
                SELECT id, name, description, banner_image,
                       status, created_at, updated_at
                FROM collections
                WHERE status = 'ACTIVE'
                ORDER BY created_at DESC
                LIMIT 6
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                collections.add(mapCollection(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch seasonal collections", e);
        }

        return collections;
    }


    // =========================================================
    // PRODUCT BASE SELECT
    // =========================================================

    private static final String PRODUCT_SELECT = """
            SELECT p.id, p.brand_id, p.category_id,
                   p.name, p.slug, p.description, p.short_description,
                   p.base_price, p.discount_price,
                   p.gender, p.material, p.care_instructions,
                   p.status, p.created_at, p.updated_at,
                   b.name AS brand_name,
                   c.name AS category_name,
                   (
                       SELECT pi.image_url
                       FROM product_images pi
                       WHERE pi.product_id = p.id
                         AND pi.is_primary = 1
                       ORDER BY pi.display_order ASC, pi.id ASC
                       LIMIT 1
                   ) AS image_url,
                   COALESCE(
                       (
                           SELECT AVG(pr.rating)
                           FROM product_reviews pr
                           WHERE pr.product_id = p.id
                             AND pr.status = 'APPROVED'
                       ),
                       0
                   ) AS average_rating,
                   (
                       SELECT COUNT(pr.id)
                       FROM product_reviews pr
                       WHERE pr.product_id = p.id
                         AND pr.status = 'APPROVED'
                       ) AS review_count
            FROM products p
            LEFT JOIN brands b ON p.brand_id = b.id
            LEFT JOIN categories c ON p.category_id = c.id
            """;

    // =========================================================
    // 7. FEATURED PRODUCTS
    // =========================================================

    @Override
    public List<Product> getFeaturedProducts() {

        List<Product> products = new ArrayList<>();

        String sql = PRODUCT_SELECT + """
                WHERE p.status = 'ACTIVE'
                ORDER BY p.created_at DESC
                LIMIT 12
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch featured products", e);
        }

        return products;
    }


    // =========================================================
    // 8. TRENDING PRODUCTS
    // =========================================================

    @Override
    public List<Product> getTrendingProducts() {

        List<Product> products = new ArrayList<>();

        String sql = PRODUCT_SELECT + """
                WHERE p.status = 'ACTIVE'
                  AND EXISTS (
                      SELECT 1
                      FROM order_items oi
                      JOIN product_variants pv
                        ON oi.variant_id = pv.id
                      WHERE pv.product_id = p.id
                  )
                ORDER BY (
                    SELECT COALESCE(SUM(oi.quantity), 0)
                    FROM order_items oi
                    JOIN product_variants pv
                        ON oi.variant_id = pv.id
                    WHERE pv.product_id = p.id
                ) DESC
                LIMIT 12
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch trending products", e);
        }

        return products;
    }


    // =========================================================
    // 9. NEW ARRIVALS
    // =========================================================

    @Override
    public List<Product> getNewArrivals() {

        List<Product> products = new ArrayList<>();

        String sql = PRODUCT_SELECT + """
                WHERE p.status = 'ACTIVE'
                ORDER BY p.created_at DESC
                LIMIT 12
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch new arrivals", e);
        }

        return products;
    }


    // =========================================================
    // 10. BEST SELLING PRODUCTS
    // =========================================================

    @Override
    public List<Product> getBestSellingProducts() {

        List<Product> products = new ArrayList<>();

        String sql = PRODUCT_SELECT + """
                WHERE p.status = 'ACTIVE'
                ORDER BY (
                    SELECT COALESCE(SUM(oi.quantity), 0)
                    FROM order_items oi
                    JOIN product_variants pv
                        ON oi.variant_id = pv.id
                    WHERE pv.product_id = p.id
                ) DESC
                LIMIT 12
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch best selling products", e);
        }

        return products;
    }


    // =========================================================
    // 11. SALE PRODUCTS
    // =========================================================

    @Override
    public List<Product> getSaleProducts() {

        List<Product> products = new ArrayList<>();

        String sql = PRODUCT_SELECT + """
                WHERE p.status = 'ACTIVE'
                  AND p.discount_price IS NOT NULL
                  AND p.discount_price < p.base_price
                ORDER BY (p.base_price - p.discount_price) DESC
                LIMIT 12
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch sale products", e);
        }

        return products;
    }


    // =========================================================
    // 12. FLASH SALE PRODUCTS
    // =========================================================

    @Override
    public List<Product> getFlashSaleProducts() {

        List<Product> products = new ArrayList<>();

        String sql = PRODUCT_SELECT + """
                WHERE p.status = 'ACTIVE'
                  AND p.discount_price IS NOT NULL
                  AND p.discount_price < p.base_price
                ORDER BY ((p.base_price - p.discount_price) / p.base_price) DESC
                LIMIT 8
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch flash sale products", e);
        }

        return products;
    }


    // =========================================================
    // 13. DEAL PRODUCTS
    // =========================================================

    @Override
    public List<Product> getDealProducts() {

        List<Product> products = new ArrayList<>();

        String sql = PRODUCT_SELECT + """
                WHERE p.status = 'ACTIVE'
                  AND p.discount_price IS NOT NULL
                  AND p.discount_price < p.base_price
                ORDER BY p.discount_price ASC
                LIMIT 12
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch deal products", e);
        }

        return products;
    }


    // =========================================================
    // 14. TOP BRANDS
    // =========================================================

    @Override
    public List<Brand> getTopBrands() {

        List<Brand> brands = new ArrayList<>();

        String sql = """
                SELECT b.id, b.name, b.description,
                       b.logo_url, b.status, b.created_at
                FROM brands b
                LEFT JOIN products p
                       ON p.brand_id = b.id
                      AND p.status = 'ACTIVE'
                WHERE b.status = 'ACTIVE'
                GROUP BY b.id, b.name, b.description,
                         b.logo_url, b.status, b.created_at
                ORDER BY COUNT(p.id) DESC
                LIMIT 10
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                brands.add(mapBrand(rs));
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch top brands", e);
        }

        return brands;
    }


    // =========================================================
    // MAPPING METHODS
    // =========================================================

    private Banner mapBanner(ResultSet rs) throws Exception {

        Banner banner = new Banner();

        banner.setId(rs.getLong("id"));
        banner.setTitle(rs.getString("title"));
        banner.setSubtitle(rs.getString("subtitle"));
        banner.setImageUrl(rs.getString("image_url"));
        banner.setMobileImageUrl(rs.getString("mobile_image_url"));
        banner.setButtonText(rs.getString("button_text"));
        banner.setRedirectUrl(rs.getString("redirect_url"));
        banner.setDisplayOrder(rs.getInt("display_order"));

        if (rs.getTimestamp("start_date") != null) {
            banner.setStartDate(
                    rs.getTimestamp("start_date").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("end_date") != null) {
            banner.setEndDate(
                    rs.getTimestamp("end_date").toLocalDateTime()
            );
        }

        banner.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            banner.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            banner.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return banner;
    }


    private Category mapCategory(ResultSet rs) throws Exception {

        Category category = new Category();

        category.setId(rs.getLong("id"));
        category.setName(rs.getString("name"));
        category.setSlug(rs.getString("slug"));

        long parentId = rs.getLong("parent_id");

        if (!rs.wasNull()) {
            category.setParentId(parentId);
        }

        category.setDescription(rs.getString("description"));
        category.setImageUrl(rs.getString("image_url"));
        category.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            category.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            category.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return category;
    }


    private Collection mapCollection(ResultSet rs) throws Exception {

        Collection collection = new Collection();

        collection.setId(rs.getLong("id"));
        collection.setName(rs.getString("name"));
        collection.setDescription(rs.getString("description"));
        collection.setBannerImage(rs.getString("banner_image"));
        collection.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            collection.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            collection.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return collection;
    }


    private Product mapProduct(ResultSet rs) throws Exception {

        Product product = new Product();

        product.setId(rs.getLong("id"));

        long brandId = rs.getLong("brand_id");
        if (!rs.wasNull()) {
            product.setBrandId(brandId);
        }

        long categoryId = rs.getLong("category_id");
        if (!rs.wasNull()) {
            product.setCategoryId(categoryId);
        }

        product.setName(rs.getString("name"));
        product.setSlug(rs.getString("slug"));
        product.setDescription(rs.getString("description"));
        product.setShortDescription(rs.getString("short_description"));

        product.setBasePrice(rs.getBigDecimal("base_price"));
        product.setDiscountPrice(rs.getBigDecimal("discount_price"));

        product.setGender(rs.getString("gender"));
        product.setMaterial(rs.getString("material"));
        product.setCareInstructions(rs.getString("care_instructions"));
        product.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            product.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            product.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        try {
            product.setBrandName(rs.getString("brand_name"));
        } catch (Exception ignored) {}

        try {
            product.setCategoryName(rs.getString("category_name"));
        } catch (Exception ignored) {}

        try {
            product.setImageUrl(rs.getString("image_url"));
        } catch (Exception ignored) {}

        try {
            product.setAverageRating(rs.getBigDecimal("average_rating"));
        } catch (Exception ignored) {}

        try {
            product.setReviewCount(rs.getInt("review_count"));
        } catch (Exception ignored) {}

        return product;
    }


    private Brand mapBrand(ResultSet rs) throws Exception {

        Brand brand = new Brand();

        brand.setId(rs.getLong("id"));
        brand.setName(rs.getString("name"));
        brand.setDescription(rs.getString("description"));
        brand.setLogoUrl(rs.getString("logo_url"));
        brand.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            brand.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return brand;
    }
}
