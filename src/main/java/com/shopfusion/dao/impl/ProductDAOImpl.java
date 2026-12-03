package com.shopfusion.dao.impl;

import com.shopfusion.dao.ProductDAO;
import com.shopfusion.model.Product;
import com.shopfusion.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAOImpl implements ProductDAO {

    /*
     * Important:
     * product_images and product_reviews ni direct JOIN cheyyakunda
     * subqueries use chestunnam.
     *
     * Reason:
     * Oka product ki multiple images/reviews unte
     * duplicate product rows ravakunda prevent chestundi.
     */

    private static final String BASE_SELECT = """
        SELECT
            p.id,
            p.brand_id,
            p.category_id,
            p.name,
            p.slug,
            p.short_description,
            p.description,
            p.base_price,
            p.discount_price,
            p.gender,
            p.material,
            p.care_instructions,
            p.status,
            p.created_at,
            p.updated_at,

            b.name AS brand_name,
            c.name AS category_name,
            c.slug AS category_slug,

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

        LEFT JOIN brands b
            ON p.brand_id = b.id

        LEFT JOIN categories c
            ON p.category_id = c.id
        """;

    @Override
    public List<Product> getAllProducts() {

        String sql = BASE_SELECT + """
            WHERE p.status = 'ACTIVE'
            ORDER BY p.id ASC
            """;

        return executeProductList(sql);
    }

    @Override
    public Product getProductById(Long productId) {

        String sql = BASE_SELECT + """
            WHERE p.id = ?
              AND p.status = 'ACTIVE'
            """;

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setLong(1, productId);

            try (ResultSet rs = statement.executeQuery()) {

                if (rs.next()) {
                    return mapProduct(rs);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public List<Product> getProductsByCategory(String categorySlug) {

        String sql = BASE_SELECT + """
            WHERE p.status = 'ACTIVE'
              AND c.slug = ?
              AND c.status = 'ACTIVE'
            ORDER BY p.id ASC
            """;

        return executeProductList(sql, categorySlug);
    }

    @Override
    public List<Product> getProductsByBrand(Long brandId) {

        String sql = BASE_SELECT + """
            WHERE p.status = 'ACTIVE'
              AND p.brand_id = ?
              AND b.status = 'ACTIVE'
            ORDER BY p.id ASC
            """;

        return executeProductList(sql, brandId);
    }

    @Override
    public List<Product> searchProducts(String keyword) {

        String sql = BASE_SELECT + """
            WHERE p.status = 'ACTIVE'
              AND (
                    LOWER(p.name) LIKE ?
                    OR LOWER(p.description) LIKE ?
                    OR LOWER(p.short_description) LIKE ?
                    OR LOWER(b.name) LIKE ?
                    OR LOWER(c.name) LIKE ?
                  )
            ORDER BY p.id ASC
            """;

        String searchPattern = "%" + keyword.toLowerCase() + "%";

        return executeProductList(
                sql,
                searchPattern,
                searchPattern,
                searchPattern,
                searchPattern,
                searchPattern
        );
    }

    @Override
    public List<Product> getFeaturedProducts() {

        String sql = BASE_SELECT + """
            WHERE p.status = 'ACTIVE'
            ORDER BY p.id ASC
            LIMIT 8
            """;

        return executeProductList(sql);
    }

    @Override
    public List<Product> getTrendingProducts() {

        String sql = BASE_SELECT + """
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
            LIMIT 8
            """;

        return executeProductList(sql);
    }

    @Override
    public List<Product> getNewArrivals() {

        String sql = BASE_SELECT + """
            WHERE p.status = 'ACTIVE'
            ORDER BY p.created_at DESC
            LIMIT 8
            """;

        return executeProductList(sql);
    }

    @Override
    public List<Product> getBestSellingProducts() {

        String sql = BASE_SELECT + """
            WHERE p.status = 'ACTIVE'
            ORDER BY (
                SELECT COALESCE(SUM(oi.quantity), 0)
                FROM order_items oi
                JOIN product_variants pv
                    ON oi.variant_id = pv.id
                WHERE pv.product_id = p.id
            ) DESC
            LIMIT 8
            """;

        return executeProductList(sql);
    }

    @Override
    public List<Product> getSaleProducts() {

        String sql = BASE_SELECT + """
            WHERE p.status = 'ACTIVE'
              AND p.discount_price IS NOT NULL
              AND p.discount_price < p.base_price
            ORDER BY
                ((p.base_price - p.discount_price) / p.base_price) DESC
            LIMIT 8
            """;

        return executeProductList(sql);
    }

    private List<Product> executeProductList(
            String sql,
            Object... parameters
    ) {

        List<Product> products = new ArrayList<>();

        try (
                Connection connection = DBConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            for (int i = 0; i < parameters.length; i++) {

                statement.setObject(i + 1, parameters[i]);
            }

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    products.add(mapProduct(rs));
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();
        }

        return products;
    }

    private Product mapProduct(ResultSet rs) throws SQLException {

        Product product = new Product();

        product.setId(rs.getLong("id"));
        product.setBrandId(rs.getLong("brand_id"));
        product.setCategoryId(rs.getLong("category_id"));

        product.setName(rs.getString("name"));
        product.setSlug(rs.getString("slug"));

        product.setShortDescription(
                rs.getString("short_description")
        );

        product.setDescription(
                rs.getString("description")
        );

        product.setBasePrice(
                rs.getBigDecimal("base_price")
        );

        product.setDiscountPrice(
                rs.getBigDecimal("discount_price")
        );

        product.setGender(
                rs.getString("gender")
        );

        product.setMaterial(
                rs.getString("material")
        );

        product.setCareInstructions(
                rs.getString("care_instructions")
        );

        product.setStatus(
                rs.getString("status")
        );

        Timestamp createdTimestamp =
                rs.getTimestamp("created_at");

        if (createdTimestamp != null) {

            product.setCreatedAt(
                    createdTimestamp.toLocalDateTime()
            );
        }

        Timestamp updatedTimestamp =
                rs.getTimestamp("updated_at");

        if (updatedTimestamp != null) {

            product.setUpdatedAt(
                    updatedTimestamp.toLocalDateTime()
            );
        }

        product.setBrandName(
                rs.getString("brand_name")
        );

        product.setCategoryName(
                rs.getString("category_name")
        );

        product.setCategorySlug(
                rs.getString("category_slug")
        );

        product.setImageUrl(
                rs.getString("image_url")
        );

        product.setAverageRating(
                rs.getBigDecimal("average_rating")
        );

        product.setReviewCount(
                rs.getInt("review_count")
        );

        return product;
    }

    @Override
    public Product getProductDetailsById(Long productId) {
        Product product = getProductById(productId);
        if (product == null) {
            return null;
        }

        product.setImages(getProductImages(productId));
        product.setVariants(getProductVariants(productId));

        if ((product.getImageUrl() == null || product.getImageUrl().isBlank()) && !product.getImages().isEmpty()) {
            product.setImageUrl(product.getImages().get(0).getImageUrl());
        }

        return product;
    }

    @Override
    public List<com.shopfusion.model.ProductImage> getProductImages(Long productId) {
        List<com.shopfusion.model.ProductImage> images = new ArrayList<>();
        String sql = """
            SELECT id, product_id, image_url, alt_text, display_order, is_primary, created_at
            FROM product_images
            WHERE product_id = ?
            ORDER BY is_primary DESC, display_order ASC, id ASC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.shopfusion.model.ProductImage img = new com.shopfusion.model.ProductImage();
                    img.setId(rs.getLong("id"));
                    img.setProductId(rs.getLong("product_id"));
                    img.setImageUrl(rs.getString("image_url"));
                    img.setAltText(rs.getString("alt_text"));
                    img.setDisplayOrder(rs.getInt("display_order"));
                    img.setIsPrimary(rs.getBoolean("is_primary"));
                    Timestamp ts = rs.getTimestamp("created_at");
                    if (ts != null) {
                        img.setCreatedAt(ts.toLocalDateTime());
                    }
                    images.add(img);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return images;
    }

    @Override
    public List<com.shopfusion.model.ProductVariant> getProductVariants(Long productId) {
        List<com.shopfusion.model.ProductVariant> variants = new ArrayList<>();
        String sql = """
            SELECT 
                pv.id,
                pv.product_id,
                pv.sku,
                pv.size,
                pv.color,
                pv.color_code,
                pv.price,
                pv.discount_price,
                pv.weight,
                pv.status,
                COALESCE(inv.available_quantity, 0) AS available_quantity,
                COALESCE(inv.reserved_quantity, 0) AS reserved_quantity,
                COALESCE(inv.reorder_level, 5) AS reorder_level
            FROM product_variants pv
            LEFT JOIN inventory inv ON pv.id = inv.variant_id
            WHERE pv.product_id = ?
              AND pv.status = 'ACTIVE'
            ORDER BY pv.id ASC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.shopfusion.model.ProductVariant variant = new com.shopfusion.model.ProductVariant();
                    variant.setId(rs.getLong("id"));
                    variant.setProductId(rs.getLong("product_id"));
                    variant.setSku(rs.getString("sku"));
                    variant.setSize(rs.getString("size"));
                    variant.setColor(rs.getString("color"));
                    variant.setColorCode(rs.getString("color_code"));
                    variant.setPrice(rs.getBigDecimal("price"));
                    variant.setDiscountPrice(rs.getBigDecimal("discount_price"));
                    variant.setWeight(rs.getBigDecimal("weight"));
                    variant.setStatus(rs.getString("status"));
                    variant.setAvailableQuantity(rs.getInt("available_quantity"));
                    variant.setReservedQuantity(rs.getInt("reserved_quantity"));
                    variant.setReorderLevel(rs.getInt("reorder_level"));
                    variants.add(variant);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return variants;
    }
}
