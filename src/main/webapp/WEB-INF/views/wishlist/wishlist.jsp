<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>My Wishlist | ShopFusion</title>

    <!-- Header CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">

    <!-- Wishlist CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/wishlist.css">
</head>
<body>

<!-- Header -->
<jsp:include page="../common/header.jsp"/>

<main class="sf-wishlist-page">
    <div class="sf-wishlist-container">

        <!-- Breadcrumb Navigation -->
        <nav class="wishlist-breadcrumbs" aria-label="Breadcrumb">
            <a href="${pageContext.request.contextPath}/home">Home</a>
            <span class="crumb-sep">/</span>
            <a href="${pageContext.request.contextPath}/orders">My Account</a>
            <span class="crumb-sep">/</span>
            <span class="crumb-current">My Wishlist</span>
        </nav>

        <!-- Page Header -->
        <header class="wishlist-page-header">
            <div class="wishlist-title-wrap">
                <h1 class="wishlist-title">My Wishlist</h1>
                <span class="wishlist-count-badge" id="wishlistCountDisplay">
                    (<span id="wishlistHeaderCount">${not empty wishlistItemCount ? wishlistItemCount : 0}</span> ${wishlistItemCount == 1 ? 'item' : 'items'})
                </span>
            </div>
            <div class="wishlist-header-action">
                <a href="${pageContext.request.contextPath}/products">Continue Shopping &rarr;</a>
            </div>
        </header>

        <!-- Empty Wishlist State -->
        <section class="wishlist-empty-state" id="wishlistEmptyState" style="${empty wishlistItems ? 'display: flex;' : 'display: none;'}">
            <div class="wishlist-empty-icon">
                <svg viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78L12 21.23l8.84-8.84a5.5 5.5 0 0 0 0-7.78z"/>
                </svg>
            </div>
            <h2 class="wishlist-empty-title">Your Wishlist is Empty</h2>
            <p class="wishlist-empty-description">
                Explore our curated fashion collection and tap the heart icon on any product you love to save it here for later.
            </p>
            <a href="${pageContext.request.contextPath}/products" class="btn-wishlist-shop">
                <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                    <circle cx="9" cy="21" r="1"/>
                    <circle cx="20" cy="21" r="1"/>
                    <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
                </svg>
                <span>Explore Products</span>
            </a>
        </section>

        <!-- Product Grid -->
        <section class="wishlist-grid" id="wishlistGrid" style="${not empty wishlistItems ? 'display: grid;' : 'display: none;'}">
            <c:forEach items="${wishlistItems}" var="item">
                <article class="wishlist-card" id="wishlistItem_${item.productId}" data-product-id="${item.productId}">

                    <!-- Image Showcase -->
                    <div class="wishlist-image-container">
                        <a href="${pageContext.request.contextPath}/product?id=${item.productId}" class="wishlist-image-link" aria-label="View ${item.productName}">
                            <c:choose>
                                <c:when test="${not empty item.productImage}">
                                    <img src="${pageContext.request.contextPath}${item.productImage}"
                                         alt="<c:out value='${item.productName}'/>"
                                         loading="lazy">
                                </c:when>
                                <c:otherwise>
                                    <div class="wishlist-no-image">
                                        <span>No Image</span>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </a>

                        <!-- Stock Status Badge -->
                        <span class="wishlist-stock-pill ${item.inStock ? 'in-stock' : 'out-of-stock'}">
                            ${item.inStock ? 'In Stock' : 'Out of Stock'}
                        </span>

                        <!-- Quick Remove Button -->
                        <button type="button"
                                class="wishlist-quick-remove"
                                data-product-id="${item.productId}"
                                aria-label="Remove <c:out value='${item.productName}'/> from wishlist"
                                title="Remove from wishlist">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M18 6L6 18M6 6l12 12"/>
                            </svg>
                        </button>
                    </div>

                    <!-- Card Body -->
                    <div class="wishlist-card-body">
                        <h2 class="wishlist-item-title">
                            <a href="${pageContext.request.contextPath}/product?id=${item.productId}">
                                <c:out value="${item.productName}"/>
                            </a>
                        </h2>

                        <!-- Price Row -->
                        <div class="wishlist-item-price-row">
                            <c:choose>
                                <c:when test="${not empty item.productDiscountPrice and item.productDiscountPrice > 0 and item.productDiscountPrice < item.productPrice}">
                                    <span class="wishlist-selling-price">&#8377;<fmt:formatNumber value="${item.productDiscountPrice}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                    <span class="wishlist-original-price">&#8377;<fmt:formatNumber value="${item.productPrice}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                </c:when>
                                <c:otherwise>
                                    <span class="wishlist-selling-price">&#8377;<fmt:formatNumber value="${item.productPrice}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <!-- Card Action Buttons -->
                        <div class="wishlist-card-actions">
                            <a href="${pageContext.request.contextPath}/product?id=${item.productId}" class="btn-wishlist-view">
                                View Details
                            </a>
                            <button type="button" class="btn-wishlist-remove" data-product-id="${item.productId}">
                                <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                                    <path d="M3 6h18M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                                </svg>
                                <span>Remove</span>
                            </button>
                        </div>
                    </div>

                </article>
            </c:forEach>
        </section>

    </div>
</main>

<!-- Wishlist Notification Toast -->
<div class="wishlist-toast" id="wishlistToast" role="status" aria-live="polite">
    <span class="toast-message" id="toastMessage"></span>
</div>

<!-- Wishlist Client Script -->
<script>
document.addEventListener("DOMContentLoaded", function () {
    const contextPath = "${pageContext.request.contextPath}";
    const csrfTokenMeta = document.querySelector('meta[name="csrf-token"]');
    const csrfToken = csrfTokenMeta ? csrfTokenMeta.getAttribute("content") : "";

    const headerCountElem = document.getElementById("wishlistHeaderCount");
    const countDisplayElem = document.getElementById("wishlistCountDisplay");
    const gridElem = document.getElementById("wishlistGrid");
    const emptyStateElem = document.getElementById("wishlistEmptyState");
    const headerBadge = document.getElementById("headerWishlistBadge");

    function showToast(message, isError) {
        const toast = document.getElementById("wishlistToast");
        const msgElem = document.getElementById("toastMessage");
        if (!toast || !msgElem) return;

        msgElem.textContent = message;
        toast.className = "wishlist-toast show" + (isError ? " toast-error" : "");
        setTimeout(function () {
            toast.className = "wishlist-toast";
        }, 3200);
    }

    function updateCounts(newCount) {
        if (headerCountElem) {
            headerCountElem.textContent = newCount;
        }
        if (countDisplayElem) {
            countDisplayElem.textContent = "(" + newCount + " " + (newCount === 1 ? "item" : "items") + ")";
        }
        if (headerBadge) {
            headerBadge.textContent = newCount;
            headerBadge.style.display = newCount > 0 ? "flex" : "none";
        }
    }

    async function removeWishlistItem(productId, cardElem) {
        if (!productId) return;

        try {
            const formData = new URLSearchParams();
            formData.append("productId", productId);
            if (csrfToken) {
                formData.append("_csrf", csrfToken);
            }

            const response = await fetch(contextPath + "/wishlist/remove", {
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
                showToast("Security validation failed. Please refresh the page.", true);
                return;
            }

            const data = await response.json();
            if (data.success || data.status === "SUCCESS_REMOVED" || data.status === "NOT_IN_WISHLIST") {
                // Animate card removal
                if (cardElem) {
                    cardElem.classList.add("removing");
                    setTimeout(function () {
                        cardElem.remove();
                        const remainingCards = gridElem ? gridElem.querySelectorAll(".wishlist-card").length : 0;
                        updateCounts(data.itemCount !== undefined ? data.itemCount : remainingCards);

                        if (remainingCards === 0) {
                            if (gridElem) gridElem.style.display = "none";
                            if (emptyStateElem) emptyStateElem.style.display = "flex";
                        }
                    }, 300);
                }

                showToast(data.message || "Product removed from your wishlist.", false);
            } else {
                showToast(data.message || "Failed to remove product from wishlist.", true);
            }
        } catch (err) {
            showToast("A network error occurred. Please try again.", true);
        }
    }

    // Attach click events on all remove buttons
    document.querySelectorAll(".wishlist-quick-remove, .btn-wishlist-remove").forEach(function (btn) {
        btn.addEventListener("click", function (e) {
            e.preventDefault();
            e.stopPropagation();

            const productId = this.getAttribute("data-product-id");
            const cardElem = document.getElementById("wishlistItem_" + productId) || this.closest(".wishlist-card");
            removeWishlistItem(productId, cardElem);
        });
    });
});
</script>

</body>
</html>
