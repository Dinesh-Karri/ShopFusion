<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">

    <title>ShopFusion | Premium Fashion</title>

    <!-- Header CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">

    <!-- Home CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/home.css">

    <!-- Footer CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/footer.css">
</head>

<body>

<!-- =====================================================
     HEADER
===================================================== -->
<jsp:include page="../common/header.jsp"/>


<!-- =====================================================
     HERO CAROUSEL
===================================================== -->
<section class="hero-section" aria-label="Featured Promotions">
    <div class="hero-carousel">
        <c:choose>
            <c:when test="${not empty activeBanners}">
                <c:forEach var="banner" items="${activeBanners}" varStatus="status">
                    <div class="hero-slide ${status.first ? 'active' : ''}">
                        <c:choose>
                            <c:when test="${not empty banner.redirectUrl}">
                                <a href="${pageContext.request.contextPath}${banner.redirectUrl}" class="hero-slide-link" aria-label="${banner.title}">
                                    <img src="${pageContext.request.contextPath}${banner.imageUrl}" alt="${banner.title != null ? banner.title : 'ShopFusion Banner'}">
                                </a>
                            </c:when>
                            <c:otherwise>
                                <img src="${pageContext.request.contextPath}${banner.imageUrl}" alt="${banner.title != null ? banner.title : 'ShopFusion Banner'}">
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </c:when>
            <c:otherwise>
                <!-- Safe Fallback Slides -->
                <div class="hero-slide active">
                    <img src="${pageContext.request.contextPath}/images/banners/hero-01.png" alt="ShopFusion New Season Collection">
                </div>
                <div class="hero-slide">
                    <img src="${pageContext.request.contextPath}/images/banners/hero-02.png" alt="ShopFusion Everyday Style">
                </div>
                <div class="hero-slide">
                    <img src="${pageContext.request.contextPath}/images/banners/hero-03.png" alt="ShopFusion New Collection">
                </div>
            </c:otherwise>
        </c:choose>

        <!-- PREVIOUS -->
        <button class="hero-arrow hero-prev" type="button" aria-label="Previous slide">
            <svg viewBox="0 0 24 24" aria-hidden="true">
                <path d="M15 18l-6-6 6-6"/>
            </svg>
        </button>

        <!-- NEXT -->
        <button class="hero-arrow hero-next" type="button" aria-label="Next slide">
            <svg viewBox="0 0 24 24" aria-hidden="true">
                <path d="M9 18l6-6-6-6"/>
            </svg>
        </button>

        <!-- DOTS -->
        <div class="hero-dots">
            <c:choose>
                <c:when test="${not empty activeBanners}">
                    <c:forEach var="banner" items="${activeBanners}" varStatus="status">
                        <button class="hero-dot ${status.first ? 'active' : ''}" type="button" aria-label="Slide ${status.index + 1}"></button>
                    </c:forEach>
                </c:when>
                <c:otherwise>
                    <button class="hero-dot active" type="button" aria-label="Slide 1"></button>
                    <button class="hero-dot" type="button" aria-label="Slide 2"></button>
                    <button class="hero-dot" type="button" aria-label="Slide 3"></button>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</section>


<!-- =====================================================
     SHOP BY CATEGORY
===================================================== -->
<section class="category-section" aria-label="Shop by Category">
    <div class="category-heading">
        <div class="category-heading-left">
            <span class="category-eyebrow">EXPLORE</span>
            <h2>Shop by Category</h2>
        </div>
        <div class="category-heading-actions">
            <!-- Scroll Arrow Buttons -->
            <button type="button" class="category-nav-arrow category-arrow-prev" id="categoryScrollPrev" aria-label="Scroll left">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="15 18 9 12 15 6"></polyline>
                </svg>
            </button>
            <button type="button" class="category-nav-arrow category-arrow-next" id="categoryScrollNext" aria-label="Scroll right">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                    <polyline points="9 18 15 12 9 6"></polyline>
                </svg>
            </button>
        </div>
    </div>

    <div class="category-scroll-container" id="categoryScrollContainer">
        <div class="category-row">
            <c:forEach var="category" items="${featuredCategories}">
                <a href="${pageContext.request.contextPath}/products?category=${category.slug}" class="category-item">
                    <div class="category-visual">
                        <div class="category-glow"></div>
                        <img src="${pageContext.request.contextPath}${category.imageUrl}" alt="${category.name}" loading="lazy">
                    </div>
                    <div class="category-name">
                        ${category.name}
                    </div>
                </a>
            </c:forEach>
        </div>
    </div>
</section>


<!-- =====================================================
     FEATURED PRODUCTS SECTION
===================================================== -->
<c:if test="${not empty featuredProducts}">
    <section class="home-products-section featured-section" aria-label="Featured Products">
        <div class="home-section-heading">
            <div class="home-section-heading-left">
                <span class="home-section-eyebrow">CURATED SELECTION</span>
                <h2>Featured Products</h2>
            </div>
            <a href="${pageContext.request.contextPath}/products" class="category-view-all">
                View All
                <svg viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M5 12h13"></path>
                    <path d="M13 6l6 6-6 6"></path>
                </svg>
            </a>
        </div>

        <div class="home-products-grid">
            <c:forEach var="product" items="${featuredProducts}">
                <article class="product-card">
                    <!-- IMAGE AREA -->
                    <div class="product-image-wrapper">
                        <a href="${pageContext.request.contextPath}/product?id=${product.id}" class="product-image-link" tabindex="-1" aria-hidden="true">
                            <div class="product-image">
                                <c:choose>
                                    <c:when test="${not empty product.imageUrl}">
                                        <img src="${pageContext.request.contextPath}${product.imageUrl}" alt="${product.name}" loading="lazy">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="no-image">
                                            <span>No Image</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </a>

                        <!-- SALE / DISCOUNT BADGE -->
                        <c:if test="${product.hasDiscount}">
                            <span class="sale-badge">
                                ${product.discountPercentage}% OFF
                            </span>
                        </c:if>

                        <!-- WISHLIST BUTTON -->
                        <button type="button"
                                class="wishlist-button ${not empty wishlistProductIds and wishlistProductIds.contains(product.id) ? 'active in-wishlist' : ''}"
                                aria-label="${not empty wishlistProductIds and wishlistProductIds.contains(product.id) ? 'Remove ' += product.name += ' from wishlist' : 'Add ' += product.name += ' to wishlist'}"
                                data-product-id="${product.id}">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78L12 21.23l8.84-8.84a5.5 5.5 0 0 0 0-7.78z"/>
                            </svg>
                        </button>
                    </div>

                    <!-- PRODUCT INFORMATION -->
                    <div class="product-info">
                        <div class="product-meta">
                            <c:if test="${not empty product.brandName}">
                                <span class="product-brand">${product.brandName}</span>
                            </c:if>
                            <c:if test="${not empty product.categoryName}">
                                <span class="product-category-tag">${product.categoryName}</span>
                            </c:if>
                        </div>

                        <!-- PRODUCT NAME -->
                        <h3 class="product-name-heading">
                            <a href="${pageContext.request.contextPath}/product?id=${product.id}" class="product-name" title="${product.name}">
                                ${product.name}
                            </a>
                        </h3>

                        <!-- RATING & REVIEWS -->
                        <div class="product-rating">
                            <c:choose>
                                <c:when test="${not empty product.reviewCount and product.reviewCount > 0}">
                                    <div class="stars" aria-label="Rated ${product.formattedAverageRating} out of 5 stars">
                                        <c:forEach var="star" begin="1" end="5">
                                            <span class="star ${star <= product.ratingStars ? 'filled' : ''}">★</span>
                                        </c:forEach>
                                    </div>
                                    <span class="rating-number">${product.formattedAverageRating}</span>
                                    <span class="review-count">(${product.reviewCount})</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="no-rating">No reviews yet</span>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <!-- PRICE -->
                        <div class="product-price-container">
                            <div class="product-price">
                                <c:choose>
                                    <c:when test="${product.hasDiscount}">
                                        <span class="sale-price">
                                            ₹<fmt:formatNumber value="${product.discountPrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                        <span class="original-price">
                                            ₹<fmt:formatNumber value="${product.basePrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                        <span class="discount-pill">
                                            ${product.discountPercentage}% OFF
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="sale-price">
                                            ₹<fmt:formatNumber value="${product.basePrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <!-- STOCK STATE -->
                        <c:if test="${not product.inStock}">
                            <div class="out-of-stock-label">Out of Stock</div>
                        </c:if>
                    </div>
                </article>
            </c:forEach>
        </div>
    </section>
</c:if>


<!-- =====================================================
     TRENDING PRODUCTS SECTION
===================================================== -->
<c:if test="${not empty trendingProducts}">
    <section class="home-products-section trending-section" aria-label="Trending Products">
        <div class="home-section-heading">
            <div class="home-section-heading-left">
                <span class="home-section-eyebrow">POPULAR NOW</span>
                <h2>Trending Products</h2>
            </div>
            <a href="${pageContext.request.contextPath}/products" class="category-view-all">
                View All
                <svg viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M5 12h13"></path>
                    <path d="M13 6l6 6-6 6"></path>
                </svg>
            </a>
        </div>

        <div class="home-products-grid">
            <c:forEach var="product" items="${trendingProducts}">
                <article class="product-card">
                    <!-- IMAGE AREA -->
                    <div class="product-image-wrapper">
                        <a href="${pageContext.request.contextPath}/product?id=${product.id}" class="product-image-link" tabindex="-1" aria-hidden="true">
                            <div class="product-image">
                                <c:choose>
                                    <c:when test="${not empty product.imageUrl}">
                                        <img src="${pageContext.request.contextPath}${product.imageUrl}" alt="${product.name}" loading="lazy">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="no-image">
                                            <span>No Image</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </a>

                        <!-- SALE / DISCOUNT BADGE -->
                        <c:if test="${product.hasDiscount}">
                            <span class="sale-badge">
                                ${product.discountPercentage}% OFF
                            </span>
                        </c:if>

                        <!-- WISHLIST BUTTON -->
                        <button type="button"
                                class="wishlist-button ${not empty wishlistProductIds and wishlistProductIds.contains(product.id) ? 'active in-wishlist' : ''}"
                                aria-label="${not empty wishlistProductIds and wishlistProductIds.contains(product.id) ? 'Remove ' += product.name += ' from wishlist' : 'Add ' += product.name += ' to wishlist'}"
                                data-product-id="${product.id}">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78L12 21.23l8.84-8.84a5.5 5.5 0 0 0 0-7.78z"/>
                            </svg>
                        </button>
                    </div>

                    <!-- PRODUCT INFORMATION -->
                    <div class="product-info">
                        <div class="product-meta">
                            <c:if test="${not empty product.brandName}">
                                <span class="product-brand">${product.brandName}</span>
                            </c:if>
                            <c:if test="${not empty product.categoryName}">
                                <span class="product-category-tag">${product.categoryName}</span>
                            </c:if>
                        </div>

                        <!-- PRODUCT NAME -->
                        <h3 class="product-name-heading">
                            <a href="${pageContext.request.contextPath}/product?id=${product.id}" class="product-name" title="${product.name}">
                                ${product.name}
                            </a>
                        </h3>

                        <!-- RATING & REVIEWS -->
                        <div class="product-rating">
                            <c:choose>
                                <c:when test="${not empty product.reviewCount and product.reviewCount > 0}">
                                    <div class="stars" aria-label="Rated ${product.formattedAverageRating} out of 5 stars">
                                        <c:forEach var="star" begin="1" end="5">
                                            <span class="star ${star <= product.ratingStars ? 'filled' : ''}">★</span>
                                        </c:forEach>
                                    </div>
                                    <span class="rating-number">${product.formattedAverageRating}</span>
                                    <span class="review-count">(${product.reviewCount})</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="no-rating">No reviews yet</span>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <!-- PRICE -->
                        <div class="product-price-container">
                            <div class="product-price">
                                <c:choose>
                                    <c:when test="${product.hasDiscount}">
                                        <span class="sale-price">
                                            ₹<fmt:formatNumber value="${product.discountPrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                        <span class="original-price">
                                            ₹<fmt:formatNumber value="${product.basePrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                        <span class="discount-pill">
                                            ${product.discountPercentage}% OFF
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="sale-price">
                                            ₹<fmt:formatNumber value="${product.basePrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <!-- STOCK STATE -->
                        <c:if test="${not product.inStock}">
                            <div class="out-of-stock-label">Out of Stock</div>
                        </c:if>
                    </div>
                </article>
            </c:forEach>
        </div>
    </section>
</c:if>


<!-- =====================================================
     FEATURED COLLECTIONS SECTION (CONDITIONAL)
===================================================== -->
<c:if test="${not empty featuredCollections}">
    <section class="home-collections-section" aria-label="Featured Collections">
        <div class="home-section-heading">
            <div class="home-section-heading-left">
                <span class="home-section-eyebrow">CURATED CAPSULES</span>
                <h2>Featured Collections</h2>
            </div>
            <a href="${pageContext.request.contextPath}/collections" class="category-view-all">
                View All
                <svg viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M5 12h13"></path>
                    <path d="M13 6l6 6-6 6"></path>
                </svg>
            </a>
        </div>
        <div class="collections-grid">
            <c:forEach var="col" items="${featuredCollections}">
                <a href="${pageContext.request.contextPath}/products?collection=${col.id}" class="collection-card">
                    <c:choose>
                        <c:when test="${not empty col.bannerImage}">
                            <img src="${pageContext.request.contextPath}${col.bannerImage}" alt="${col.name}" loading="lazy">
                        </c:when>
                        <c:otherwise>
                            <img src="${pageContext.request.contextPath}/images/banners/hero-01.png" alt="${col.name}" loading="lazy">
                        </c:otherwise>
                    </c:choose>
                    <div class="collection-overlay">
                        <h3>${col.name}</h3>
                        <c:if test="${not empty col.description}">
                            <p>${col.description}</p>
                        </c:if>
                    </div>
                </a>
            </c:forEach>
        </div>
    </section>
</c:if>


<!-- =====================================================
     TOP BRANDS SECTION
===================================================== -->
<c:if test="${not empty topBrands}">
    <section class="brands-section" aria-label="Top Brands">
        <div class="brands-heading">
            <div class="brands-heading-left">
                <span class="brands-eyebrow">PREMIUM PARTNERS</span>
                <h2>Top Brands</h2>
            </div>
            <a href="${pageContext.request.contextPath}/products" class="category-view-all">
                Explore All
                <svg viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M5 12h13"></path>
                    <path d="M13 6l6 6-6 6"></path>
                </svg>
            </a>
        </div>

        <div class="brands-grid">
            <c:forEach var="brand" items="${topBrands}">
                <a href="${pageContext.request.contextPath}/products?brand=${brand.id}" class="brand-card">
                    <div class="brand-logo-wrap">
                        <c:choose>
                            <c:when test="${not empty brand.logoUrl}">
                                <img src="${pageContext.request.contextPath}${brand.logoUrl}" alt="${brand.name}" loading="lazy">
                            </c:when>
                            <c:otherwise>
                                <span class="brand-name-fallback">${brand.name}</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                    <span class="brand-name">${brand.name}</span>
                </a>
            </c:forEach>
        </div>
    </section>
</c:if>


<!-- =====================================================
     RECENTLY VIEWED SECTION
===================================================== -->
<c:if test="${not empty recentlyViewedProducts}">
    <section class="recently-viewed-section" aria-label="Recently Viewed Products">
        <div class="recently-viewed-heading">
            <div class="recently-viewed-heading-left">
                <span class="recently-viewed-eyebrow">YOUR BROWSING HISTORY</span>
                <h2>Recently Viewed</h2>
            </div>
        </div>

        <div class="recently-viewed-grid">
            <c:forEach var="item" items="${recentlyViewedProducts}">
                <article class="product-card">
                    <!-- IMAGE AREA -->
                    <div class="product-image-wrapper">
                        <a href="${pageContext.request.contextPath}/product?id=${item.productId}" class="product-image-link" tabindex="-1" aria-hidden="true">
                            <div class="product-image">
                                <c:choose>
                                    <c:when test="${not empty item.productImage}">
                                        <img src="${pageContext.request.contextPath}${item.productImage}" alt="${item.productName}" loading="lazy">
                                    </c:when>
                                    <c:otherwise>
                                        <div class="no-image">
                                            <span>No Image</span>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </a>

                        <!-- SALE / DISCOUNT BADGE -->
                        <c:if test="${item.hasDiscount}">
                            <span class="sale-badge">
                                ${item.discountPercentage}% OFF
                            </span>
                        </c:if>

                        <!-- WISHLIST BUTTON -->
                        <button type="button"
                                class="wishlist-button ${not empty wishlistProductIds and wishlistProductIds.contains(item.productId) ? 'active in-wishlist' : ''}"
                                aria-label="${not empty wishlistProductIds and wishlistProductIds.contains(item.productId) ? 'Remove ' += item.productName += ' from wishlist' : 'Add ' += item.productName += ' to wishlist'}"
                                data-product-id="${item.productId}">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78L12 21.23l8.84-8.84a5.5 5.5 0 0 0 0-7.78z"/>
                            </svg>
                        </button>
                    </div>

                    <!-- PRODUCT INFORMATION -->
                    <div class="product-info">
                        <div class="product-meta">
                            <c:if test="${not empty item.brandName}">
                                <span class="product-brand">${item.brandName}</span>
                            </c:if>
                            <c:if test="${not empty item.categoryName}">
                                <span class="product-category-tag">${item.categoryName}</span>
                            </c:if>
                        </div>

                        <!-- PRODUCT NAME -->
                        <h3 class="product-name-heading">
                            <a href="${pageContext.request.contextPath}/product?id=${item.productId}" class="product-name" title="${item.productName}">
                                ${item.productName}
                            </a>
                        </h3>

                        <!-- RATING & REVIEWS -->
                        <div class="product-rating">
                            <c:choose>
                                <c:when test="${item.reviewCount > 0}">
                                    <div class="stars" aria-label="Rated ${item.averageRating} out of 5 stars">
                                        <c:forEach var="star" begin="1" end="5">
                                            <span class="star ${star <= item.averageRating ? 'filled' : ''}">★</span>
                                        </c:forEach>
                                    </div>
                                    <span class="rating-number"><fmt:formatNumber value="${item.averageRating}" maxFractionDigits="1" minFractionDigits="1"/></span>
                                    <span class="review-count">(${item.reviewCount})</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="no-rating">No reviews yet</span>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <!-- PRICE -->
                        <div class="product-price-container">
                            <div class="product-price">
                                <c:choose>
                                    <c:when test="${item.hasDiscount}">
                                        <span class="sale-price">
                                            ₹<fmt:formatNumber value="${item.productDiscountPrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                        <span class="original-price">
                                            ₹<fmt:formatNumber value="${item.productPrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                        <span class="discount-pill">
                                            ${item.discountPercentage}% OFF
                                        </span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="sale-price">
                                            ₹<fmt:formatNumber value="${item.productPrice}" type="number" minFractionDigits="2" maxFractionDigits="2"/>
                                        </span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <!-- STOCK STATE -->
                        <c:if test="${not item.inStock}">
                            <div class="out-of-stock-label">Out of Stock</div>
                        </c:if>
                    </div>
                </article>
            </c:forEach>
        </div>
    </section>
</c:if>


<!-- =====================================================
     FOOTER
===================================================== -->
<jsp:include page="../common/footer.jsp"/>


<!-- =====================================================
     JAVASCRIPT
===================================================== -->
<script src="${pageContext.request.contextPath}/js/home.js"></script>

<script>
    document.addEventListener("DOMContentLoaded", function () {
        const contextPath = "${pageContext.request.contextPath}";
        const csrfTokenMeta = document.querySelector('meta[name="csrf-token"]');
        const csrfToken = csrfTokenMeta ? csrfTokenMeta.getAttribute("content") : "";
        const headerWishlistBadge = document.getElementById("headerWishlistBadge");

        const wishlistButtons = document.querySelectorAll(".wishlist-button");
        wishlistButtons.forEach(function (button) {
            button.addEventListener("click", async function (event) {
                event.preventDefault();
                event.stopPropagation();

                const productId = this.getAttribute("data-product-id");
                if (!productId) return;

                const matchingButtons = document.querySelectorAll('.wishlist-button[data-product-id="' + productId + '"]');
                matchingButtons.forEach(btn => btn.disabled = true);

                try {
                    const formData = new URLSearchParams();
                    formData.append("productId", productId);
                    if (csrfToken) {
                        formData.append("_csrf", csrfToken);
                    }

                    const response = await fetch(contextPath + "/wishlist/toggle", {
                        method: "POST",
                        headers: {
                            "Content-Type": "application/x-www-form-urlencoded",
                            "X-CSRF-Token": csrfToken
                        },
                        body: formData.toString()
                    });

                    if (response.status === 401) {
                        const returnUrl = encodeURIComponent(window.location.pathname + window.location.search);
                        window.location.href = contextPath + "/auth/login?redirect=" + returnUrl;
                        return;
                    }

                    if (response.status === 403) {
                        alert("Security token validation failed. Please refresh the page and try again.");
                        return;
                    }

                    const data = await response.json();
                    if (data.success) {
                        matchingButtons.forEach(function (btn) {
                            if (data.inWishlist) {
                                btn.classList.add("active", "in-wishlist");
                                const currentLabel = btn.getAttribute("aria-label") || "";
                                btn.setAttribute("aria-label", currentLabel.replace("Add ", "Remove ").replace(" to wishlist", " from wishlist"));
                            } else {
                                btn.classList.remove("active", "in-wishlist");
                                const currentLabel = btn.getAttribute("aria-label") || "";
                                btn.setAttribute("aria-label", currentLabel.replace("Remove ", "Add ").replace(" from wishlist", " to wishlist"));
                            }
                        });

                        if (headerWishlistBadge && data.itemCount !== undefined) {
                            headerWishlistBadge.textContent = data.itemCount;
                            headerWishlistBadge.style.display = data.itemCount > 0 ? "flex" : "none";
                        }
                    } else {
                        alert(data.message || "Unable to update wishlist at this time.");
                    }
                } catch (err) {
                    console.error("Wishlist error:", err);
                } finally {
                    matchingButtons.forEach(btn => btn.disabled = false);
                }
            });
        });
    });
</script>

</body>
</html>
