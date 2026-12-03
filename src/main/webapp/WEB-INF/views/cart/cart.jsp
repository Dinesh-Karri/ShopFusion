<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shopping Bag | ShopFusion — Premium Fashion</title>

    <!-- Header CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">

    <!-- Cart CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/cart.css">
</head>
<body>

<!-- Header -->
<jsp:include page="../common/header.jsp"/>

<main class="sf-cart-page">
    <div class="sf-cart-container">

        <!-- Flash Messages -->
        <c:if test="${not empty successMessage}">
            <div class="sf-cart-alert sf-cart-alert-success" role="alert">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                    <polyline points="22 4 12 14.01 9 11.01"/>
                </svg>
                <span><c:out value="${successMessage}"/></span>
            </div>
        </c:if>

        <c:if test="${not empty errorMessage}">
            <div class="sf-cart-alert sf-cart-alert-error" role="alert">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="12" r="10"/>
                    <line x1="12" y1="8" x2="12" y2="12"/>
                    <line x1="12" y1="16" x2="12.01" y2="16"/>
                </svg>
                <span><c:out value="${errorMessage}"/></span>
            </div>
        </c:if>

        <c:choose>
            <%-- =========================================================
                 EMPTY CART STATE
                 ========================================================= --%>
            <c:when test="${empty cart or empty cart.items}">
                <div class="sf-cart-empty-card">
                    <div class="sf-empty-icon-box">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M4 5h2l2 11h10l2-8H7"/>
                            <circle cx="10" cy="20" r="1.5"/>
                            <circle cx="18" cy="20" r="1.5"/>
                        </svg>
                    </div>
                    <h1 class="sf-empty-title">Your Shopping Bag is Empty</h1>
                    <p class="sf-empty-desc">
                        Looks like you haven't added any luxury fashion items to your bag yet. Explore our curated collections and discover timeless essentials.
                    </p>
                    <a href="${pageContext.request.contextPath}/products" class="sf-btn-continue">
                        <span>Continue Shopping</span>
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <line x1="5" y1="12" x2="19" y2="12"/>
                            <polyline points="12 5 19 12 12 19"/>
                        </svg>
                    </a>
                </div>
            </c:when>

            <%-- =========================================================
                 ACTIVE CART WITH ITEMS
                 ========================================================= --%>
            <c:otherwise>
                <div class="sf-cart-header">
                    <div>
                        <h1 class="sf-cart-title">Shopping Bag</h1>
                        <span class="sf-cart-count-badge">
                            ${cart.totalQuantity} ${cart.totalQuantity == 1 ? 'item' : 'items'} in your bag
                        </span>
                    </div>

                    <!-- Clear Bag Form -->
                    <form action="${pageContext.request.contextPath}/cart/clear" method="post" onsubmit="return confirm('Are you sure you want to empty your shopping bag?');">
                        <button type="submit" class="sf-clear-cart-btn">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <polyline points="3 6 5 6 21 6"/>
                                <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                            </svg>
                            <span>Clear Bag</span>
                        </button>
                    </form>
                </div>

                <div class="sf-cart-grid">

                    <!-- Cart Items Column -->
                    <div class="sf-cart-items-card">
                        <c:forEach items="${cart.items}" var="item">
                            <div class="sf-cart-item-row">

                                <!-- Visual -->
                                <div class="sf-cart-item-visual">
                                    <c:choose>
                                        <c:when test="${not empty item.imageUrl}">
                                            <img src="${pageContext.request.contextPath}${item.imageUrl}" alt="${item.productName}" loading="lazy">
                                        </c:when>
                                        <c:otherwise>
                                            <div class="sf-cart-item-visual-fallback">ShopFusion</div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                                <!-- Details -->
                                <div class="sf-cart-item-details">
                                    <div>
                                        <c:if test="${not empty item.brandName}">
                                            <div class="sf-cart-item-brand"><c:out value="${item.brandName}"/></div>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/product?id=${item.productId}" class="sf-cart-item-name">
                                            <c:out value="${item.productName}"/>
                                        </a>

                                        <div class="sf-cart-item-meta">
                                            <c:if test="${not empty item.size}">
                                                <span class="sf-cart-meta-badge">Size: <c:out value="${item.size}"/></span>
                                            </c:if>
                                            <c:if test="${not empty item.color}">
                                                <span class="sf-cart-meta-badge">Color: <c:out value="${item.color}"/></span>
                                            </c:if>
                                            <c:if test="${not empty item.sku}">
                                                <span class="sf-cart-meta-badge">SKU: <c:out value="${item.sku}"/></span>
                                            </c:if>
                                        </div>

                                        <div class="sf-cart-item-unit-price">
                                            Unit Price: <strong>&#8377;<c:out value="${item.formattedUnitPrice}"/></strong>
                                        </div>
                                    </div>

                                    <!-- Controls (Quantity & Remove) -->
                                    <div class="sf-cart-item-actions">
                                        <!-- Quantity Picker -->
                                        <div class="sf-cart-qty-picker">
                                            <!-- Decrement Form -->
                                            <form action="${pageContext.request.contextPath}/cart/update" method="post" style="display:inline;">
                                                <input type="hidden" name="cartItemId" value="${item.id}">
                                                <input type="hidden" name="quantity" value="${item.quantity - 1}">
                                                <button type="submit"
                                                        class="sf-cart-qty-btn"
                                                        ${item.quantity <= 1 ? 'disabled' : ''}
                                                        aria-label="Decrease quantity">
                                                    &minus;
                                                </button>
                                            </form>

                                            <span class="sf-cart-qty-display">${item.quantity}</span>

                                            <!-- Increment Form -->
                                            <form action="${pageContext.request.contextPath}/cart/update" method="post" style="display:inline;">
                                                <input type="hidden" name="cartItemId" value="${item.id}">
                                                <input type="hidden" name="quantity" value="${item.quantity + 1}">
                                                <button type="submit"
                                                        class="sf-cart-qty-btn"
                                                        ${item.quantity >= item.availableQuantity ? 'disabled' : ''}
                                                        aria-label="Increase quantity">
                                                    &plus;
                                                </button>
                                            </form>
                                        </div>

                                        <!-- Remove Item Form -->
                                        <form action="${pageContext.request.contextPath}/cart/remove" method="post" class="sf-cart-remove-form" onsubmit="return confirm('Remove this product from your bag?');">
                                            <input type="hidden" name="cartItemId" value="${item.id}">
                                            <button type="submit">
                                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                    <line x1="18" y1="6" x2="6" y2="18"/>
                                                    <line x1="6" y1="6" x2="18" y2="18"/>
                                                </svg>
                                                <span>Remove</span>
                                            </button>
                                        </form>
                                    </div>
                                </div>

                                <!-- Line Total & Stock Warning -->
                                <div class="sf-cart-item-pricing">
                                    <div class="sf-cart-line-total">
                                        &#8377;<c:out value="${item.formattedLineTotal}"/>
                                    </div>

                                    <c:choose>
                                        <c:when test="${item.outOfStock}">
                                            <span class="sf-cart-stock-warning">Out of stock</span>
                                        </c:when>
                                        <c:when test="${item.quantityExceeded}">
                                            <span class="sf-cart-stock-warning">Exceeds available stock (${item.availableQuantity} max)</span>
                                        </c:when>
                                        <c:when test="${item.availableQuantity <= 5}">
                                            <span class="sf-cart-stock-warning">Only ${item.availableQuantity} left</span>
                                        </c:when>
                                    </c:choose>
                                </div>

                            </div>
                        </c:forEach>
                    </div>

                    <!-- Cart Summary Column -->
                    <div class="sf-cart-summary-card">
                        <h2 class="sf-summary-title">Order Summary</h2>

                        <div class="sf-summary-rows">
                            <div class="sf-summary-row">
                                <span>Bag Subtotal (${cart.totalQuantity} items)</span>
                                <span class="val">&#8377;<c:out value="${cart.formattedSubtotal}"/></span>
                            </div>

                            <div class="sf-summary-row">
                                <span>Shipping Estimate</span>
                                <span class="val" style="color: #10b981; font-weight: 600;">FREE</span>
                            </div>

                            <div class="sf-summary-row">
                                <span>Estimated Taxes</span>
                                <span class="val">Calculated at checkout</span>
                            </div>

                            <div class="sf-summary-divider"></div>

                            <div class="sf-summary-total-row">
                                <span>Estimated Total</span>
                                <span class="sf-summary-grand-total">&#8377;<c:out value="${cart.formattedSubtotal}"/></span>
                            </div>
                        </div>

                        <!-- Proceed to Checkout Button -->
                        <a href="${pageContext.request.contextPath}/checkout" class="sf-btn-checkout" style="text-decoration: none;">
                            <span>Proceed to Checkout</span>
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <line x1="5" y1="12" x2="19" y2="12"/>
                                <polyline points="12 5 19 12 12 19"/>
                            </svg>
                        </a>

                        <!-- Trust Features -->
                        <div class="sf-summary-trust-badges">
                            <div class="sf-trust-item">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                                </svg>
                                <span>256-Bit SSL Encrypted Checkout</span>
                            </div>
                            <div class="sf-trust-item">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <circle cx="12" cy="12" r="10"/>
                                    <path d="m9 12 2 2 4-4"/>
                                </svg>
                                <span>100% Authentic Fashion Guaranteed</span>
                            </div>
                            <div class="sf-trust-item">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <polyline points="23 4 23 10 17 10"/>
                                    <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
                                </svg>
                                <span>Easy 30-Day Hassle-Free Returns</span>
                            </div>
                        </div>

                    </div>

                </div>
            </c:otherwise>
        </c:choose>

    </div>
</main>

</body>
</html>
