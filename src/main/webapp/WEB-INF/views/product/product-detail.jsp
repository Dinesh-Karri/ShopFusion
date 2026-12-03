<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title><c:choose><c:when test="${not empty product}">${product.name} | ShopFusion</c:when><c:otherwise>Product Not Found | ShopFusion</c:otherwise></c:choose></title>

    <!-- Header CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">

    <!-- Product Detail CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/product-detail.css">
</head>
<body>

<!-- Header -->
<jsp:include page="../common/header.jsp"/>

<main class="detail-page-container">

    <!-- =====================================================
         NOT FOUND / ERROR STATE
         ===================================================== -->
    <c:if test="${notFound}">
        <section class="not-found-container">
            <div class="not-found-icon">
                <svg viewBox="0 0 24 24" aria-hidden="true">
                    <circle cx="11" cy="11" r="7"/>
                    <path d="M16.5 16.5L21 21"/>
                    <path d="M8 11h6"/>
                </svg>
            </div>
            <h1>Product Not Found</h1>
            <p>${not empty errorMessage ? errorMessage : 'The requested fashion product could not be located in our catalog.'}</p>
            <div class="not-found-actions">
                <a href="${pageContext.request.contextPath}/products" class="btn-primary">Browse All Products</a>
                <a href="${pageContext.request.contextPath}/home" class="btn-secondary">Return to Home</a>
            </div>
        </section>
    </c:if>

    <!-- =====================================================
         PRODUCT DETAIL CONTENT
         ===================================================== -->
    <c:if test="${not notFound and not empty product}">

        <!-- Breadcrumbs -->
        <nav class="sf-breadcrumb" aria-label="Breadcrumb">
            <a href="${pageContext.request.contextPath}/home">Home</a>
            <span class="breadcrumb-separator">/</span>
            <a href="${pageContext.request.contextPath}/products">Products</a>
            <c:if test="${not empty product.categoryName}">
                <span class="breadcrumb-separator">/</span>
                <a href="${pageContext.request.contextPath}/products${not empty product.categorySlug ? '?category='.concat(product.categorySlug) : ''}">${product.categoryName}</a>
            </c:if>
            <span class="breadcrumb-separator">/</span>
            <span class="breadcrumb-current">${product.name}</span>
        </nav>

        <!-- Product Grid Layout -->
        <section class="product-detail-layout">

            <!-- =========================
                 LEFT: IMAGE GALLERY
                 ========================= -->
            <div class="gallery-column">

                <div class="gallery-wrapper">

                    <!-- Thumbnails Strip (if multiple images exist) -->
                    <c:if test="${not empty product.images and product.images.size() > 1}">
                        <div class="thumbnails-strip" aria-label="Product image thumbnails">
                            <c:forEach items="${product.images}" var="img" varStatus="loop">
                                <button type="button"
                                        class="thumbnail-btn ${loop.first ? 'active' : ''}"
                                        data-full-src="${pageContext.request.contextPath}${img.imageUrl}"
                                        aria-label="View product image ${loop.count}">
                                    <img src="${pageContext.request.contextPath}${img.imageUrl}"
                                         alt="${not empty img.altText ? img.altText : product.name}"
                                         loading="lazy">
                                </button>
                            </c:forEach>
                        </div>
                    </c:if>

                    <!-- Main Showcase Image Container -->
                    <div class="main-image-container">

                        <!-- SALE BADGE -->
                        <c:if test="${product.hasDiscount}">
                            <span class="detail-sale-badge" id="detailSaleBadge">
                                ${product.discountPercentage}% OFF
                            </span>
                        </c:if>

                        <!-- WISHLIST BUTTON -->
                        <button type="button"
                                class="detail-wishlist-btn ${inWishlist ? 'active in-wishlist' : ''}"
                                aria-label="${inWishlist ? 'Remove ' += product.name += ' from wishlist' : 'Add ' += product.name += ' to wishlist'}"
                                data-product-id="${product.id}"
                                id="detailWishlistBtn">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78L12 21.23l8.84-8.84a5.5 5.5 0 0 0 0-7.78z"/>
                            </svg>
                        </button>

                        <div class="main-image-frame">
                            <c:choose>
                                <c:when test="${not empty product.imageUrl}">
                                    <img id="mainProductImage"
                                         src="${pageContext.request.contextPath}${product.imageUrl}"
                                         alt="${product.name}"
                                         loading="eager">
                                </c:when>
                                <c:otherwise>
                                    <div class="no-image-detail">
                                        <span>No Image Available</span>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>

                    </div>

                </div>

            </div>

            <!-- =========================
                 RIGHT: PRODUCT DETAILS
                 ========================= -->
            <div class="info-column">

                <!-- Brand & Category -->
                <div class="detail-meta-top">
                    <span class="detail-brand-name">${product.brandName}</span>
                    <span class="detail-category-badge">${product.categoryName}</span>
                </div>

                <!-- Product Name -->
                <h1 class="detail-product-title">${product.name}</h1>

                <!-- SKU & Rating Row -->
                <div class="detail-sub-row">
                    <div class="detail-rating">
                        <c:choose>
                            <c:when test="${not empty product.reviewCount and product.reviewCount > 0}">
                                <div class="detail-stars" aria-label="Rated ${product.formattedAverageRating} out of 5 stars">
                                    <c:forEach begin="1" end="5" var="star">
                                        <span class="star ${star <= product.ratingStars ? 'filled' : ''}">★</span>
                                    </c:forEach>
                                </div>
                                <span class="rating-val">${product.formattedAverageRating}</span>
                                <span class="review-counter">(${product.reviewCount} ${product.reviewCount == 1 ? 'review' : 'reviews'})</span>
                            </c:when>
                            <c:otherwise>
                                <div class="detail-stars muted">
                                    <span class="star">☆</span><span class="star">☆</span><span class="star">☆</span><span class="star">☆</span><span class="star">☆</span>
                                </div>
                                <span class="no-reviews-note">No reviews yet</span>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="detail-sku">
                        <span>SKU: </span>
                        <strong id="currentSku">${not empty product.defaultVariant ? product.defaultVariant.sku : 'SF-PROD-' += product.id}</strong>
                    </div>
                </div>

                <div class="detail-divider"></div>

                <!-- Price Area -->
                <div class="detail-price-box">
                    <div class="detail-price-main">
                        <span class="currency-symbol">&#8377;</span>
                        <span class="detail-selling-price" id="sellingPrice">
                            ${product.hasDiscount ? product.formattedDiscountPrice : product.formattedBasePrice}
                        </span>

                        <c:if test="${product.hasDiscount}">
                            <span class="detail-mrp-price" id="originalPriceWrap">
                                &#8377;<span id="originalPrice">${product.formattedBasePrice}</span>
                            </span>
                            <span class="detail-discount-badge" id="discountPill">
                                ${product.discountPercentage}% OFF
                            </span>
                        </c:if>
                    </div>
                    <span class="tax-note">Inclusive of all applicable taxes</span>
                </div>

                <!-- Stock Status Indicator -->
                <div class="detail-stock-box">
                    <span class="stock-indicator-dot ${product.inStock ? (not empty product.defaultVariant and product.defaultVariant.lowStock ? 'low-stock' : 'in-stock') : 'out-of-stock'}" id="stockDot"></span>
                    <strong class="stock-status-text" id="stockStatusText">
                        ${not empty product.defaultVariant ? product.defaultVariant.stockStatus : product.stockStatus}
                    </strong>
                </div>

                <!-- Short Description -->
                <c:if test="${not empty product.shortDescription}">
                    <p class="detail-short-description">${product.shortDescription}</p>
                </c:if>

                <!-- Variant Selection -->
                <c:if test="${not empty product.variants}">
                    <div class="variants-selection-wrapper">

                        <!-- Size Options -->
                        <div class="variant-group">
                            <label class="variant-group-label">
                                Size: <span class="selected-variant-val" id="selectedSizeLabel">${product.defaultVariant.size}</span>
                            </label>
                            <div class="variant-pill-list" id="variantOptions">
                                <c:forEach items="${product.variants}" var="variant" varStatus="loop">
                                    <button type="button"
                                            class="variant-pill ${loop.first ? 'active' : ''} ${!variant.inStock ? 'out-of-stock-pill' : ''}"
                                            data-variant-id="${variant.id}"
                                            data-sku="${variant.sku}"
                                            data-size="${variant.size}"
                                            data-color="${variant.color}"
                                            data-color-code="${variant.colorCode}"
                                            data-price="${variant.formattedPrice}"
                                            data-discount-price="${variant.formattedDiscountPrice}"
                                            data-has-discount="${variant.hasDiscount}"
                                            data-discount-percentage="${variant.discountPercentage}"
                                            data-stock="${variant.availableQuantity}"
                                            data-stock-status="${variant.stockStatus}"
                                            aria-label="Size ${variant.size} - ${variant.stockStatus}">
                                        <span>${variant.size}</span>
                                    </button>
                                </c:forEach>
                            </div>
                        </div>

                        <!-- Color Display (if available) -->
                        <c:if test="${not empty product.defaultVariant and not empty product.defaultVariant.color}">
                            <div class="variant-group">
                                <label class="variant-group-label">
                                    Color: <span class="selected-variant-val" id="selectedColorLabel">${product.defaultVariant.color}</span>
                                </label>
                                <div class="color-swatch-list">
                                    <div class="color-swatch-item active" style="background-color: ${not empty product.defaultVariant.colorCode ? product.defaultVariant.colorCode : '#333333'};" title="${product.defaultVariant.color}"></div>
                                </div>
                            </div>
                        </c:if>

                    </div>
                </c:if>

                <!-- Quantity & Add to Cart -->
                <form action="${pageContext.request.contextPath}/cart/add" method="post" id="addToCartForm" class="purchase-controls-box">
                    <input type="hidden" name="variantId" id="selectedVariantId" value="${not empty product.defaultVariant ? product.defaultVariant.id : ''}">

                    <!-- Quantity Counter -->
                    <div class="quantity-field">
                        <label class="quantity-label" for="quantityInput">Quantity</label>
                        <div class="quantity-control">
                            <button type="button" class="qty-btn" id="qtyMinusBtn" aria-label="Decrease quantity">&minus;</button>
                            <input type="number"
                                   id="quantityInput"
                                   name="quantity"
                                   class="qty-input"
                                   value="1"
                                   min="1"
                                   max="${not empty product.defaultVariant and product.defaultVariant.availableQuantity > 0 ? product.defaultVariant.availableQuantity : 10}"
                                   readonly>
                            <button type="button" class="qty-btn" id="qtyPlusBtn" aria-label="Increase quantity">&plus;</button>
                        </div>
                    </div>

                    <!-- Action Buttons -->
                    <div class="action-buttons-group">
                        <button type="submit"
                                id="addToCartBtn"
                                class="btn-add-to-cart ${!product.inStock ? 'btn-disabled' : ''}"
                                ${!product.inStock ? 'disabled' : ''}>
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M4 5h2l2 11h10l2-8H7"/>
                                <circle cx="10" cy="20" r="1.5"/>
                                <circle cx="18" cy="20" r="1.5"/>
                            </svg>
                            <span>Add to Cart</span>
                        </button>
                        <button type="button"
                                id="detailWishlistActionBtn"
                                class="btn-detail-wishlist ${inWishlist ? 'active in-wishlist' : ''}"
                                data-product-id="${product.id}"
                                aria-label="${inWishlist ? 'Remove ' += product.name += ' from wishlist' : 'Add ' += product.name += ' to wishlist'}">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78L12 21.23l8.84-8.84a5.5 5.5 0 0 0 0-7.78z"/>
                            </svg>
                            <span class="wishlist-action-text">${inWishlist ? 'Wishlisted' : 'Wishlist'}</span>
                        </button>
                    </div>

                </form>

                <!-- Trust Badges -->
                <div class="trust-features-grid">
                    <div class="trust-feature-item">
                        <svg viewBox="0 0 24 24" aria-hidden="true">
                            <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                        </svg>
                        <div>
                            <strong>100% Original</strong>
                            <span>Authentic brand fashion</span>
                        </div>
                    </div>

                    <div class="trust-feature-item">
                        <svg viewBox="0 0 24 24" aria-hidden="true">
                            <path d="M1 3h15v13H1z"/>
                            <path d="M16 8h4l3 3v5h-7V8z"/>
                            <circle cx="5.5" cy="18.5" r="2.5"/>
                            <circle cx="18.5" cy="18.5" r="2.5"/>
                        </svg>
                        <div>
                            <strong>Fast Shipping</strong>
                            <span>Free on orders over &#8377;999</span>
                        </div>
                    </div>

                    <div class="trust-feature-item">
                        <svg viewBox="0 0 24 24" aria-hidden="true">
                            <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
                            <circle cx="12" cy="10" r="3"/>
                        </svg>
                        <div>
                            <strong>Easy Returns</strong>
                            <span>7-day return guarantee</span>
                        </div>
                    </div>
                </div>

                <!-- Product Specifications & Details Tabs -->
                <div class="product-tabs-section">

                    <!-- Description Tab -->
                    <div class="spec-block">
                        <h2 class="spec-title">Product Description</h2>
                        <div class="spec-content">
                            <c:choose>
                                <c:when test="${not empty product.description}">
                                    <p>${product.description}</p>
                                </c:when>
                                <c:when test="${not empty product.shortDescription}">
                                    <p>${product.shortDescription}</p>
                                </c:when>
                                <c:otherwise>
                                    <p>Crafted with premium materials designed for exceptional comfort and lasting style.</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <!-- Material & Care Tab -->
                    <c:if test="${not empty product.material or not empty product.careInstructions}">
                        <div class="spec-block">
                            <h2 class="spec-title">Material &amp; Care</h2>
                            <div class="spec-content">
                                <c:if test="${not empty product.material}">
                                    <div class="spec-row">
                                        <span class="spec-label">Material Composition:</span>
                                        <span class="spec-value">${product.material}</span>
                                    </div>
                                </c:if>
                                <c:if test="${not empty product.careInstructions}">
                                    <div class="spec-row">
                                        <span class="spec-label">Care Instructions:</span>
                                        <span class="spec-value">${product.careInstructions}</span>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                    </c:if>

                    <!-- Product Specifications -->
                    <div class="spec-block">
                        <h2 class="spec-title">Specifications</h2>
                        <div class="spec-table">
                            <c:if test="${not empty product.brandName}">
                                <div class="spec-row">
                                    <span class="spec-label">Brand:</span>
                                    <span class="spec-value">${product.brandName}</span>
                                </div>
                            </c:if>
                            <c:if test="${not empty product.categoryName}">
                                <div class="spec-row">
                                    <span class="spec-label">Category:</span>
                                    <span class="spec-value">${product.categoryName}</span>
                                </div>
                            </c:if>
                            <c:if test="${not empty product.gender}">
                                <div class="spec-row">
                                    <span class="spec-label">Ideal For:</span>
                                    <span class="spec-value">${product.gender}</span>
                                </div>
                            </c:if>
                            <c:if test="${not empty product.status}">
                                <div class="spec-row">
                                    <span class="spec-label">Status:</span>
                                    <span class="spec-value">${product.status}</span>
                                </div>
                            </c:if>
                        </div>
                    </div>

                </div>

            </div>

        </section>

        <!-- =====================================================
             CUSTOMER REVIEWS & RATINGS SECTION
             ===================================================== -->
        <section class="product-reviews-section" id="reviewsSection">
            <div class="reviews-container">
                <div class="reviews-header">
                    <span class="reviews-eyebrow">FEEDBACK &amp; RATINGS</span>
                    <h2 class="reviews-title">Customer Reviews</h2>
                </div>

                <!-- Rating Summary & Breakdown Grid -->
                <div class="reviews-overview-card">
                    <!-- Left: Average score & stars -->
                    <div class="overview-score-box">
                        <div class="overview-big-score">${ratingSummary.formattedAverageRating}</div>
                        <div class="overview-stars" aria-label="Rated ${ratingSummary.formattedAverageRating} out of 5 stars">
                            <c:forEach begin="1" end="5" var="star">
                                <span class="star ${star <= ratingSummary.ratingStars ? 'filled' : ''}">★</span>
                            </c:forEach>
                        </div>
                        <div class="overview-total-count">
                            Based on ${ratingSummary.totalReviews} ${ratingSummary.totalReviews == 1 ? 'review' : 'reviews'}
                        </div>
                    </div>

                    <!-- Right: 1-5 Star Breakdown Bars -->
                    <div class="overview-bars-box">
                        <div class="rating-bar-row">
                            <span class="bar-star-label">5 ★</span>
                            <div class="bar-track">
                                <div class="bar-fill" style="width: ${ratingSummary.fiveStarPercentage}%;"></div>
                            </div>
                            <span class="bar-count-label">${ratingSummary.fiveStarCount} (${ratingSummary.fiveStarPercentage}%)</span>
                        </div>
                        <div class="rating-bar-row">
                            <span class="bar-star-label">4 ★</span>
                            <div class="bar-track">
                                <div class="bar-fill" style="width: ${ratingSummary.fourStarPercentage}%;"></div>
                            </div>
                            <span class="bar-count-label">${ratingSummary.fourStarCount} (${ratingSummary.fourStarPercentage}%)</span>
                        </div>
                        <div class="rating-bar-row">
                            <span class="bar-star-label">3 ★</span>
                            <div class="bar-track">
                                <div class="bar-fill" style="width: ${ratingSummary.threeStarPercentage}%;"></div>
                            </div>
                            <span class="bar-count-label">${ratingSummary.threeStarCount} (${ratingSummary.threeStarPercentage}%)</span>
                        </div>
                        <div class="rating-bar-row">
                            <span class="bar-star-label">2 ★</span>
                            <div class="bar-track">
                                <div class="bar-fill" style="width: ${ratingSummary.twoStarPercentage}%;"></div>
                            </div>
                            <span class="bar-count-label">${ratingSummary.twoStarCount} (${ratingSummary.twoStarPercentage}%)</span>
                        </div>
                        <div class="rating-bar-row">
                            <span class="bar-star-label">1 ★</span>
                            <div class="bar-track">
                                <div class="bar-fill" style="width: ${ratingSummary.oneStarPercentage}%;"></div>
                            </div>
                            <span class="bar-count-label">${ratingSummary.oneStarCount} (${ratingSummary.oneStarPercentage}%)</span>
                        </div>
                    </div>
                </div>

                <!-- Review Action / Submission Area -->
                <div class="review-action-area">
                    <c:choose>
                        <%-- Scenario 1: User already submitted a review --%>
                        <c:when test="${not empty userReview}">
                            <div class="user-review-status-card">
                                <div class="user-review-header">
                                    <span class="user-review-title">Your Submitted Review</span>
                                    <span class="review-status-pill status-${userReview.status.toLowerCase()}">
                                        ${userReview.status}
                                    </span>
                                </div>
                                <div class="user-review-stars">
                                    <c:forEach begin="1" end="5" var="star">
                                        <span class="star ${star <= userReview.rating ? 'filled' : ''}">★</span>
                                    </c:forEach>
                                    <span class="user-review-date"><fmt:formatDate value="${userReview.createdAt}" pattern="MMM dd, yyyy" /></span>
                                </div>
                                <c:if test="${not empty userReview.reviewText}">
                                    <p class="user-review-body">${userReview.reviewText}</p>
                                </c:if>
                                <c:if test="${not empty userReview.reviewImages}">
                                    <div class="review-images-gallery user-review-images" style="margin-top: 12px;">
                                        <c:forEach items="${userReview.reviewImages}" var="img">
                                            <a href="${pageContext.request.contextPath}${img.imageUrl}" target="_blank" rel="noopener noreferrer" class="review-image-thumb">
                                                <img src="${pageContext.request.contextPath}${img.imageUrl}" alt="Your review photo" loading="lazy">
                                            </a>
                                        </c:forEach>
                                    </div>
                                </c:if>
                                <p class="user-review-note">

                                    <c:choose>
                                        <c:when test="${userReview.status == 'PENDING'}">
                                            Your review has been received and is awaiting moderation by our quality team.
                                        </c:when>
                                        <c:when test="${userReview.status == 'APPROVED'}">
                                            Your review is approved and visible to customers.
                                        </c:when>
                                        <c:otherwise>
                                            Your review did not meet our guidelines and was not approved.
                                        </c:otherwise>
                                    </c:choose>
                                </p>
                            </div>
                        </c:when>

                        <%-- Scenario 2: User is eligible to review --%>
                        <c:when test="${canReview}">
                            <div class="review-form-card" id="reviewFormCard">
                                <h3 class="review-form-title">Write a Review</h3>
                                <p class="review-form-subtitle">Share your verified experience with other customers</p>

                                <form id="reviewSubmitForm" class="review-form" enctype="multipart/form-data">
                                    <input type="hidden" name="productId" id="reviewProductId" value="${product.id}">
                                    <input type="hidden" name="rating" id="selectedRatingInput" value="">

                                    <div class="form-group">
                                        <label class="form-label" id="ratingPickerLabel">Overall Rating <span class="required-star">*</span></label>
                                        <div class="interactive-star-rating" role="radiogroup" aria-labelledby="ratingPickerLabel">
                                            <button type="button" class="star-btn" data-rating="1" aria-label="1 Star">&#9733;</button>
                                            <button type="button" class="star-btn" data-rating="2" aria-label="2 Stars">&#9733;</button>
                                            <button type="button" class="star-btn" data-rating="3" aria-label="3 Stars">&#9733;</button>
                                            <button type="button" class="star-btn" data-rating="4" aria-label="4 Stars">&#9733;</button>
                                            <button type="button" class="star-btn" data-rating="5" aria-label="5 Stars">&#9733;</button>
                                            <span class="rating-feedback-text" id="ratingFeedbackText">Select a rating</span>
                                        </div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label" for="reviewTextInput">Your Review (Optional)</label>
                                        <textarea id="reviewTextInput" name="reviewText" class="form-textarea" rows="4" maxlength="5000" placeholder="What did you like or dislike? How was the fit and material?"></textarea>
                                        <div class="textarea-counter"><span id="charCount">0</span> / 5000 characters</div>
                                    </div>

                                    <div class="form-group">
                                        <label class="form-label" for="reviewImagesInput">Attach Photos (Optional)</label>
                                        <div class="image-upload-wrapper">
                                            <input type="file" id="reviewImagesInput" name="images" class="form-file-input" multiple accept=".jpg,.jpeg,.png,.webp">
                                            <div class="upload-hint-text">Supported formats: JPEG, PNG, WEBP. Max 5 images, up to 5 MB each.</div>
                                            <div id="selectedImagesCount" class="selected-images-feedback" style="display: none;"></div>
                                        </div>
                                    </div>

                                    <div id="reviewAlertBox" class="review-alert" style="display: none;"></div>

                                    <button type="submit" id="submitReviewBtn" class="btn-submit-review">
                                        <span class="btn-text">Submit Review</span>
                                        <span class="btn-spinner" style="display: none;">Submitting...</span>
                                    </button>
                                </form>
                            </div>
                        </c:when>

                        <%-- Scenario 3: Logged in but not eligible --%>
                        <c:when test="${not empty sessionScope.loggedInUser}">
                            <div class="review-notice-card">
                                <span class="notice-icon">ℹ</span>
                                <div class="notice-text">
                                    <h4>Review Eligibility</h4>
                                    <p>${not empty reviewStatusMessage ? reviewStatusMessage : 'You can review this product after your order has been delivered.'}</p>
                                </div>
                            </div>
                        </c:when>

                        <%-- Scenario 4: Guest user (not logged in) --%>
                        <c:otherwise>
                            <div class="review-notice-card">
                                <span class="notice-icon">🔒</span>
                                <div class="notice-text">
                                    <h4>Have you purchased this product?</h4>
                                    <p>
                                        <c:url var="reviewLoginUrl" value="/auth/login">
                                            <c:param name="redirect" value="/product?id=${product.id}#reviewsSection"/>
                                        </c:url>
                                        <a href="${reviewLoginUrl}" class="review-login-link">Sign in</a>
                                        to share your verified customer review.
                                    </p>
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Approved Reviews List -->
                <div class="reviews-list-wrapper">
                    <h3 class="reviews-list-title">All Customer Reviews (${ratingSummary.totalReviews})</h3>

                    <c:choose>
                        <c:when test="${empty reviews}">
                            <div class="reviews-empty-state">
                                <div class="empty-icon">💬</div>
                                <h4>No reviews yet</h4>
                                <p>Be the first verified customer to share your thoughts on this product!</p>
                            </div>
                        </c:when>

                        <c:otherwise>
                            <div class="reviews-cards-list">
                                <c:forEach items="${reviews}" var="rev">
                                    <article class="review-card">
                                        <div class="review-card-top">
                                            <div class="reviewer-meta">
                                                <span class="reviewer-name">${not empty rev.userName ? rev.userName : 'ShopFusion Customer'}</span>
                                                <c:if test="${not empty rev.maskedEmail}">
                                                    <span class="reviewer-email">(${rev.maskedEmail})</span>
                                                </c:if>
                                                <c:if test="${rev.verifiedPurchase}">
                                                    <span class="verified-badge" title="Verified buyer with delivered order">
                                                        <span class="badge-icon">✓</span> Verified Purchase
                                                    </span>
                                                </c:if>
                                            </div>
                                            <div class="review-date">
                                                <fmt:formatDate value="${rev.createdAt}" pattern="MMM dd, yyyy" />
                                            </div>
                                        </div>

                                        <div class="review-card-rating">
                                            <div class="review-card-stars">
                                                <c:forEach begin="1" end="5" var="star">
                                                    <span class="star ${star <= rev.rating ? 'filled' : ''}">★</span>
                                                </c:forEach>
                                            </div>
                                        </div>

                                        <c:if test="${not empty rev.reviewText}">
                                            <p class="review-card-text">${rev.reviewText}</p>
                                        </c:if>

                                        <%-- Render attached images if any exist in DB --%>
                                        <c:if test="${not empty rev.reviewImages}">
                                            <div class="review-images-gallery">
                                                <c:forEach items="${rev.reviewImages}" var="img">
                                                    <a href="${pageContext.request.contextPath}${img.imageUrl}" target="_blank" rel="noopener noreferrer" class="review-image-thumb">
                                                        <img src="${pageContext.request.contextPath}${img.imageUrl}" alt="Customer review image" loading="lazy">
                                                    </a>
                                                </c:forEach>
                                            </div>
                                        </c:if>
                                    </article>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </section>

        <!-- =====================================================
             RELATED PRODUCTS ("YOU MAY ALSO LIKE")
             ===================================================== -->
        <c:if test="${not empty relatedProducts}">
            <section class="related-products-section">
                <div class="related-heading">
                    <span class="related-eyebrow">SHOP MORE</span>
                    <h2>You May Also Like</h2>
                </div>

                <div class="related-grid">
                    <c:forEach items="${relatedProducts}" var="rel">
                        <article class="related-card">
                            <a href="${pageContext.request.contextPath}/product?id=${rel.id}" class="related-image-link">
                                <div class="related-image-box">
                                    <img src="${pageContext.request.contextPath}${rel.imageUrl}" alt="${rel.name}" loading="lazy">
                                    <c:if test="${rel.hasDiscount}">
                                        <span class="related-sale-badge">${rel.discountPercentage}% OFF</span>
                                    </c:if>
                                </div>
                            </a>
                            <div class="related-info">
                                <span class="related-brand">${rel.brandName}</span>
                                <a href="${pageContext.request.contextPath}/product?id=${rel.id}" class="related-title">${rel.name}</a>
                                <div class="related-price">
                                    <span class="related-sale-price">&#8377;${rel.hasDiscount ? rel.formattedDiscountPrice : rel.formattedBasePrice}</span>
                                    <c:if test="${rel.hasDiscount}">
                                        <span class="related-orig-price">&#8377;${rel.formattedBasePrice}</span>
                                    </c:if>
                                </div>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </section>
        </c:if>

    </c:if>

</main>

<!-- Client-side Interaction Script -->
<script>
document.addEventListener("DOMContentLoaded", function () {

    // 1. Thumbnail image switching
    const thumbnails = document.querySelectorAll(".thumbnail-btn");
    const mainImg = document.getElementById("mainProductImage");

    thumbnails.forEach(function (thumb) {
        thumb.addEventListener("click", function () {
            const targetSrc = this.getAttribute("data-full-src");
            if (targetSrc && mainImg) {
                mainImg.src = targetSrc;
                thumbnails.forEach(t => t.classList.remove("active"));
                this.classList.add("active");
            }
        });
    });

    // 2. Wishlist heart toggle (UI only)
    const wishlistBtn = document.querySelector(".detail-wishlist-btn");
    if (wishlistBtn) {
        wishlistBtn.addEventListener("click", function (e) {
            e.preventDefault();
            this.classList.toggle("active");
            const isFav = this.classList.contains("active");
            this.setAttribute("aria-label", isFav ? "Remove from wishlist" : "Add to wishlist");
        });
    }

    // 3. Variant selection
    const variantPills = document.querySelectorAll(".variant-pill");
    const selectedSizeLabel = document.getElementById("selectedSizeLabel");
    const currentSku = document.getElementById("currentSku");
    const sellingPrice = document.getElementById("sellingPrice");
    const originalPriceWrap = document.getElementById("originalPriceWrap");
    const originalPrice = document.getElementById("originalPrice");
    const discountPill = document.getElementById("discountPill");
    const stockStatusText = document.getElementById("stockStatusText");
    const stockDot = document.getElementById("stockDot");
    const quantityInput = document.getElementById("quantityInput");
    const addToCartBtn = document.getElementById("addToCartBtn");

    variantPills.forEach(function (pill) {
        pill.addEventListener("click", function () {
            variantPills.forEach(p => p.classList.remove("active"));
            this.classList.add("active");

            const vId = this.getAttribute("data-variant-id");
            const vSku = this.getAttribute("data-sku");
            const vSize = this.getAttribute("data-size");
            const vPrice = this.getAttribute("data-price");
            const vDiscountPrice = this.getAttribute("data-discount-price");
            const vHasDiscount = this.getAttribute("data-has-discount") === "true";
            const vDiscountPercentage = this.getAttribute("data-discount-percentage");
            const vStock = parseInt(this.getAttribute("data-stock") || "0", 10);
            const vStockStatus = this.getAttribute("data-stock-status");

            if (selectedSizeLabel) selectedSizeLabel.textContent = vSize;
            if (currentSku && vSku) currentSku.textContent = vSku;

            const selectedVariantInput = document.getElementById("selectedVariantId");
            if (selectedVariantInput) {
                selectedVariantInput.value = vId;
            }

            if (addToCartBtn) {
                if (vStock <= 0) {
                    addToCartBtn.classList.add("btn-disabled");
                    addToCartBtn.disabled = true;
                } else {
                    addToCartBtn.classList.remove("btn-disabled");
                    addToCartBtn.disabled = false;
                }
            }

            // Update prices
            if (sellingPrice) {
                sellingPrice.textContent = vHasDiscount ? vDiscountPrice : vPrice;
            }
            if (originalPrice && originalPriceWrap) {
                if (vHasDiscount) {
                    originalPrice.textContent = vPrice;
                    originalPriceWrap.style.display = "inline";
                } else {
                    originalPriceWrap.style.display = "none";
                }
            }
            if (discountPill) {
                if (vHasDiscount) {
                    discountPill.textContent = vDiscountPercentage + "% OFF";
                    discountPill.style.display = "inline-block";
                } else {
                    discountPill.style.display = "none";
                }
            }

            // Update stock
            if (stockStatusText) stockStatusText.textContent = vStockStatus;
            if (stockDot) {
                stockDot.className = "stock-indicator-dot";
                if (vStock <= 0) {
                    stockDot.classList.add("out-of-stock");
                } else if (vStock <= 5) {
                    stockDot.classList.add("low-stock");
                } else {
                    stockDot.classList.add("in-stock");
                }
            }

            if (quantityInput) {
                quantityInput.max = vStock > 0 ? vStock : 1;
                if (parseInt(quantityInput.value, 10) > vStock && vStock > 0) {
                    quantityInput.value = vStock;
                }
            }
        });
    });

    // 4. Quantity controls
    const minusBtn = document.getElementById("qtyMinusBtn");
    const plusBtn = document.getElementById("qtyPlusBtn");

    if (minusBtn && plusBtn && quantityInput) {
        minusBtn.addEventListener("click", function () {
            let val = parseInt(quantityInput.value, 10) || 1;
            if (val > 1) {
                quantityInput.value = val - 1;
            }
        });

        plusBtn.addEventListener("click", function () {
            let val = parseInt(quantityInput.value, 10) || 1;
            let max = parseInt(quantityInput.max, 10) || 50;
            if (val < max) {
                quantityInput.value = val + 1;
            }
        });
    }

    // 6. Interactive Review Rating & AJAX Submission
    const starBtns = document.querySelectorAll(".interactive-star-rating .star-btn");
    const ratingInput = document.getElementById("selectedRatingInput");
    const ratingFeedback = document.getElementById("ratingFeedbackText");
    const reviewForm = document.getElementById("reviewSubmitForm");
    const reviewTextInput = document.getElementById("reviewTextInput");
    const charCount = document.getElementById("charCount");
    const reviewAlert = document.getElementById("reviewAlertBox");
    const submitReviewBtn = document.getElementById("submitReviewBtn");

    const ratingLabels = {
        1: "1 Star — Poor",
        2: "2 Stars — Fair",
        3: "3 Stars — Average",
        4: "4 Stars — Good",
        5: "5 Stars — Excellent"
    };

    if (starBtns.length > 0 && ratingInput) {
        starBtns.forEach(btn => {
            btn.addEventListener("click", function () {
                const val = parseInt(this.getAttribute("data-rating"), 10);
                ratingInput.value = val;
                if (ratingFeedback) {
                    ratingFeedback.textContent = ratingLabels[val] || (val + " Stars");
                    ratingFeedback.classList.add("selected");
                }
                starBtns.forEach(b => {
                    const bVal = parseInt(b.getAttribute("data-rating"), 10);
                    if (bVal <= val) {
                        b.classList.add("active");
                    } else {
                        b.classList.remove("active");
                    }
                });
            });

            btn.addEventListener("mouseenter", function () {
                const hoverVal = parseInt(this.getAttribute("data-rating"), 10);
                starBtns.forEach(b => {
                    const bVal = parseInt(b.getAttribute("data-rating"), 10);
                    if (bVal <= hoverVal) {
                        b.classList.add("hover");
                    } else {
                        b.classList.remove("hover");
                    }
                });
            });

            btn.addEventListener("mouseleave", function () {
                starBtns.forEach(b => b.classList.remove("hover"));
            });
        });
    }

    if (reviewTextInput && charCount) {
        reviewTextInput.addEventListener("input", function () {
            charCount.textContent = this.value.length;
        });
    }

    const reviewImagesInput = document.getElementById("reviewImagesInput");
    const selectedImagesCount = document.getElementById("selectedImagesCount");
    if (reviewImagesInput) {
        reviewImagesInput.addEventListener("change", function () {
            const files = reviewImagesInput.files;
            if (!files || files.length === 0) {
                if (selectedImagesCount) selectedImagesCount.style.display = "none";
                hideAlert();
                return;
            }
            if (files.length > 5) {
                showAlert("You can upload a maximum of 5 images.", "error");
                if (selectedImagesCount) {
                    selectedImagesCount.textContent = files.length + " files selected (exceeds limit of 5)";
                    selectedImagesCount.style.display = "block";
                }
                return;
            }
            for (let i = 0; i < files.length; i++) {
                if (files[i].size > 5 * 1024 * 1024) {
                    showAlert("File '" + files[i].name + "' exceeds maximum allowed size of 5 MB.", "error");
                    return;
                }
            }
            hideAlert();
            if (selectedImagesCount) {
                selectedImagesCount.textContent = files.length + " photo" + (files.length > 1 ? "s" : "") + " selected";
                selectedImagesCount.style.display = "block";
            }
        });
    }

    if (reviewForm) {
        reviewForm.addEventListener("submit", function (e) {
            e.preventDefault();

            if (!ratingInput || !ratingInput.value) {
                showAlert("Please select a star rating (1–5) before submitting.", "error");
                return;
            }

            const productId = document.getElementById("reviewProductId") ? document.getElementById("reviewProductId").value : "";
            const rating = ratingInput.value;
            const reviewText = reviewTextInput ? reviewTextInput.value : "";
            const csrfTokenMeta = document.querySelector('meta[name="csrf-token"]');
            const csrfToken = csrfTokenMeta ? csrfTokenMeta.getAttribute("content") : "";

            if (reviewImagesInput && reviewImagesInput.files && reviewImagesInput.files.length > 5) {
                showAlert("Maximum 5 images allowed per review.", "error");
                return;
            }

            setSubmitting(true);
            hideAlert();

            const formData = new FormData();
            formData.append("productId", productId);
            formData.append("rating", rating);
            if (reviewText && reviewText.trim().length > 0) {
                formData.append("reviewText", reviewText.trim());
            }

            if (reviewImagesInput && reviewImagesInput.files) {
                for (let i = 0; i < reviewImagesInput.files.length; i++) {
                    formData.append("images", reviewImagesInput.files[i]);
                }
            }

            fetch("${pageContext.request.contextPath}/review/submit", {
                method: "POST",
                headers: {
                    "X-CSRF-Token": csrfToken
                },
                body: formData
            })
            .then(res => res.json())
            .then(data => {
                setSubmitting(false);
                if (data.success) {
                    showAlert(data.message || "Thank you! Your review has been submitted for moderation.", "success");
                    if (submitReviewBtn) submitReviewBtn.disabled = true;
                    starBtns.forEach(b => b.disabled = true);
                    if (reviewTextInput) reviewTextInput.disabled = true;
                    if (reviewImagesInput) reviewImagesInput.disabled = true;
                } else {
                    showAlert(data.message || "Failed to submit review. Please try again.", "error");
                }
            })
            .catch(err => {
                setSubmitting(false);
                showAlert("An unexpected network error occurred. Please try again.", "error");
            });
        });
    }

    function showAlert(msg, type) {
        if (!reviewAlert) return;
        reviewAlert.textContent = msg;
        reviewAlert.className = "review-alert alert-" + type;
        reviewAlert.style.display = "block";
    }

    function hideAlert() {
        if (!reviewAlert) return;
        reviewAlert.style.display = "none";
    }

    function setSubmitting(isSubmitting) {
        if (!submitReviewBtn) return;
        const textSpan = submitReviewBtn.querySelector(".btn-text");
        const spinSpan = submitReviewBtn.querySelector(".btn-spinner");
        if (isSubmitting) {
            submitReviewBtn.disabled = true;
            if (textSpan) textSpan.style.display = "none";
            if (spinSpan) spinSpan.style.display = "inline";
        } else {
            submitReviewBtn.disabled = false;
            if (textSpan) textSpan.style.display = "inline";
            if (spinSpan) spinSpan.style.display = "none";
        }
    }

    // 7. Product Detail Wishlist Toggle (syncs floating and action buttons)
    const detailWishlistBtn = document.getElementById("detailWishlistBtn");
    const detailWishlistActionBtn = document.getElementById("detailWishlistActionBtn");
    const headerWishlistBadge = document.getElementById("headerWishlistBadge");

    async function handleDetailWishlistToggle(btn) {
        const productId = btn ? btn.getAttribute("data-product-id") : null;
        if (!productId) return;

        const csrfTokenMeta = document.querySelector('meta[name="csrf-token"]');
        const csrfToken = csrfTokenMeta ? csrfTokenMeta.getAttribute("content") : "";

        if (detailWishlistBtn) detailWishlistBtn.disabled = true;
        if (detailWishlistActionBtn) detailWishlistActionBtn.disabled = true;

        try {
            const formData = new URLSearchParams();
            formData.append("productId", productId);
            if (csrfToken) {
                formData.append("_csrf", csrfToken);
            }

            const response = await fetch("${pageContext.request.contextPath}/wishlist/toggle", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "X-CSRF-Token": csrfToken
                },
                body: formData.toString()
            });

            if (response.status === 401) {
                const returnUrl = encodeURIComponent(window.location.pathname + window.location.search);
                window.location.href = "${pageContext.request.contextPath}/auth/login?redirect=" + returnUrl;
                return;
            }

            if (response.status === 403) {
                alert("Security token validation failed. Please refresh the page and try again.");
                return;
            }

            const data = await response.json();
            if (data.success) {
                const inWishlist = data.inWishlist;
                if (detailWishlistBtn) {
                    if (inWishlist) {
                        detailWishlistBtn.classList.add("active", "in-wishlist");
                    } else {
                        detailWishlistBtn.classList.remove("active", "in-wishlist");
                    }
                }
                if (detailWishlistActionBtn) {
                    if (inWishlist) {
                        detailWishlistActionBtn.classList.add("active", "in-wishlist");
                        const text = detailWishlistActionBtn.querySelector(".wishlist-action-text");
                        if (text) text.textContent = "Wishlisted";
                    } else {
                        detailWishlistActionBtn.classList.remove("active", "in-wishlist");
                        const text = detailWishlistActionBtn.querySelector(".wishlist-action-text");
                        if (text) text.textContent = "Wishlist";
                    }
                }
                if (headerWishlistBadge && data.itemCount !== undefined) {
                    headerWishlistBadge.textContent = data.itemCount;
                    headerWishlistBadge.style.display = data.itemCount > 0 ? "flex" : "none";
                }
            } else {
                alert(data.message || "Unable to update wishlist.");
            }
        } catch (err) {
            console.error("Wishlist toggle error:", err);
        } finally {
            if (detailWishlistBtn) detailWishlistBtn.disabled = false;
            if (detailWishlistActionBtn) detailWishlistActionBtn.disabled = false;
        }
    }

    if (detailWishlistBtn) {
        detailWishlistBtn.addEventListener("click", function (e) {
            e.preventDefault();
            handleDetailWishlistToggle(this);
        });
    }
    if (detailWishlistActionBtn) {
        detailWishlistActionBtn.addEventListener("click", function (e) {
            e.preventDefault();
            handleDetailWishlistToggle(this);
        });
    }
});
</script>

</body>
</html>
