<%@ page contentType="text/html;charset=UTF-8" %>

<%@ taglib prefix="c"
           uri="jakarta.tags.core" %>

<!DOCTYPE html>

<html>

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <meta name="csrf-token" content="${sessionScope.csrfToken}">

    <title>ShopFusion - Products</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/header.css">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/products.css">

</head>

<body>

<jsp:include page="../common/header.jsp"/>


<main class="products-page">

    <!-- =========================
         PRODUCTS HEADER
         ========================= -->

    <section class="products-header">

        <div class="products-header-content">

            <span class="products-eyebrow">
                SHOPFUSION COLLECTION
            </span>

            <c:choose>
                <c:when test="${not empty param.search}">
                    <h1>
                        Search Results for &ldquo;<c:out value="${param.search}"/>&rdquo;
                    </h1>
                    <p class="products-subtitle">
                        Showing products matching your search query.
                    </p>
                </c:when>

                <c:when test="${not empty param.category}">
                    <c:choose>
                        <c:when test="${not empty products}">
                            <h1>
                                ${products[0].categoryName}
                            </h1>
                        </c:when>
                        <c:otherwise>
                            <h1 class="text-capitalize">
                                <c:out value="${param.category}"/>
                            </h1>
                        </c:otherwise>
                    </c:choose>
                    <p class="products-subtitle">
                        Discover curated fashion items in this collection.
                    </p>
                </c:when>

                <c:when test="${not empty param.brand and not empty products}">
                    <h1>
                        ${products[0].brandName}
                    </h1>
                    <p class="products-subtitle">
                        Explore exclusive fashion lines from ${products[0].brandName}.
                    </p>
                </c:when>

                <c:otherwise>
                    <h1>
                        All Products
                    </h1>
                    <p class="products-subtitle">
                        Discover our latest curated fashion collection.
                    </p>
                </c:otherwise>
            </c:choose>

        </div>

        <div class="product-count">

            <strong>
                ${products.size()}
            </strong>

            ${products.size() == 1 ? 'Product' : 'Products'}

        </div>

    </section>


    <!-- =========================
         PRODUCT GRID
         ========================= -->

    <c:if test="${not empty products}">

        <section class="product-grid">

            <c:forEach
                    var="product"
                    items="${products}">

                <article class="product-card">

                    <!-- IMAGE AREA -->

                    <div class="product-image-wrapper">

                        <a
                                href="${pageContext.request.contextPath}/product?id=${product.id}"
                                class="product-image-link"
                                tabindex="-1"
                                aria-hidden="true">

                            <div class="product-image">

                                <c:choose>

                                    <c:when test="${not empty product.imageUrl}">

                                        <img
                                                src="${pageContext.request.contextPath}${product.imageUrl}"
                                                alt="${product.name}"
                                                loading="lazy">

                                    </c:when>

                                    <c:otherwise>

                                        <div class="no-image">

                                            <span>
                                                No Image
                                            </span>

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

                        <button
                                type="button"
                                class="wishlist-button ${not empty wishlistProductIds and wishlistProductIds.contains(product.id) ? 'active in-wishlist' : ''}"
                                aria-label="${not empty wishlistProductIds and wishlistProductIds.contains(product.id) ? 'Remove ' += product.name += ' from wishlist' : 'Add ' += product.name += ' to wishlist'}"
                                data-product-id="${product.id}">

                            <svg
                                    viewBox="0 0 24 24"
                                    aria-hidden="true">

                                <path
                                        d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78L12 21.23l8.84-8.84a5.5 5.5 0 0 0 0-7.78z"/>

                            </svg>

                        </button>

                    </div>


                    <!-- PRODUCT INFORMATION -->

                    <div class="product-info">

                        <div class="product-meta">

                            <span class="product-brand">
                                ${product.brandName}
                            </span>

                            <span class="product-category-tag">
                                ${product.categoryName}
                            </span>

                        </div>


                        <!-- PRODUCT NAME -->

                        <h2 class="product-name-heading">

                            <a
                                    href="${pageContext.request.contextPath}/product?id=${product.id}"
                                    class="product-name"
                                    title="${product.name}">

                                ${product.name}

                            </a>

                        </h2>


                        <!-- RATING & REVIEWS -->

                        <div class="product-rating">

                            <c:choose>

                                <c:when test="${not empty product.reviewCount and product.reviewCount > 0}">

                                    <div class="stars"
                                         aria-label="Rated ${product.formattedAverageRating} out of 5 stars">

                                        <c:forEach
                                                begin="1"
                                                end="5"
                                                var="star">

                                            <span class="star ${star <= product.ratingStars ? 'filled' : ''}">
                                                ★
                                            </span>

                                        </c:forEach>

                                    </div>

                                    <span class="rating-number">
                                        ${product.formattedAverageRating}
                                    </span>

                                    <span class="review-count">
                                        (${product.reviewCount})
                                    </span>

                                </c:when>

                                <c:otherwise>

                                    <span class="no-rating">
                                        No reviews yet
                                    </span>

                                </c:otherwise>

                            </c:choose>

                        </div>


                        <!-- PRICING -->

                        <div class="product-price-container">

                            <div class="product-price">

                                <c:choose>

                                    <c:when test="${product.hasDiscount}">

                                        <span class="sale-price">
                                            &#8377;${product.formattedDiscountPrice}
                                        </span>

                                        <span class="original-price">
                                            &#8377;${product.formattedBasePrice}
                                        </span>

                                        <span class="discount-pill">
                                            ${product.discountPercentage}% OFF
                                        </span>

                                    </c:when>

                                    <c:otherwise>

                                        <span class="sale-price">
                                            &#8377;${product.formattedBasePrice}
                                        </span>

                                    </c:otherwise>

                                </c:choose>

                            </div>

                        </div>


                        <!-- ACTION BUTTON -->

                        <div class="product-actions">

                            <a
                                    href="${pageContext.request.contextPath}/product?id=${product.id}"
                                    class="add-to-cart-btn"
                                    aria-label="Add ${product.name} to cart">

                                <svg
                                        class="cart-btn-icon"
                                        viewBox="0 0 24 24"
                                        aria-hidden="true">

                                    <path d="M4 5h2l2 11h10l2-8H7"/>
                                    <circle cx="10" cy="20" r="1.5"/>
                                    <circle cx="18" cy="20" r="1.5"/>

                                </svg>

                                <span>
                                    Add to Cart
                                </span>

                            </a>

                        </div>

                    </div>

                </article>

            </c:forEach>

        </section>

    </c:if>


    <!-- =========================
         EMPTY STATE
         ========================= -->

    <c:if test="${empty products}">

        <section class="empty-products">

            <div class="empty-icon">

                <svg
                        viewBox="0 0 24 24"
                        aria-hidden="true">

                    <circle cx="11" cy="11" r="7"/>
                    <path d="M16.5 16.5L21 21"/>
                    <path d="M8 11h6"/>

                </svg>

            </div>

            <h2>
                No products found
            </h2>

            <p>
                We couldn't find any products matching your selection. Try another search or explore our collections.
            </p>

            <div class="empty-actions">

                <a
                        href="${pageContext.request.contextPath}/products"
                        class="back-products">

                    View All Products

                </a>

                <a
                        href="${pageContext.request.contextPath}/home"
                        class="back-home-link">

                    Back to Home

                </a>

            </div>

        </section>

    </c:if>

</main>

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

                const btn = this;
                btn.disabled = true;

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
                        if (data.inWishlist) {
                            btn.classList.add("active", "in-wishlist");
                            const currentLabel = btn.getAttribute("aria-label") || "";
                            btn.setAttribute("aria-label", currentLabel.replace("Add ", "Remove ").replace(" to wishlist", " from wishlist"));
                        } else {
                            btn.classList.remove("active", "in-wishlist");
                            const currentLabel = btn.getAttribute("aria-label") || "";
                            btn.setAttribute("aria-label", currentLabel.replace("Remove ", "Add ").replace(" from wishlist", " to wishlist"));
                        }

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
                    btn.disabled = false;
                }
            });
        });
    });
</script>

</body>

</html>
