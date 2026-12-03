<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Deals & Offers | ShopFusion — Premium Fashion</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/catalog-pages.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/footer.css">
</head>
<body>

<jsp:include page="../common/header.jsp"/>

<main class="sf-deals-page">
    <div class="sf-deals-header">
        <span class="sf-deals-eyebrow">EXCLUSIVE PROMOTIONS</span>
        <h1 class="sf-deals-title">Limited Time Deals</h1>
        <p class="sf-deals-subtitle">Enjoy premium luxury fashion at exceptional values with our handpicked daily deals and seasonal markdowns.</p>
    </div>

    <c:choose>
        <c:when test="${empty dealProducts}">
            <div class="sf-catalog-empty">
                <h2>No Active Deals Right Now</h2>
                <p>Check back soon for new markdowns, or browse our latest arrivals across all categories.</p>
                <a href="${pageContext.request.contextPath}/products" class="sf-catalog-btn">Browse All Products</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="sf-deals-grid">
                <c:forEach var="p" items="${dealProducts}">
                    <a href="${pageContext.request.contextPath}/product?id=${p.id}" class="sf-deal-card">
                        <c:if test="${p.hasDiscount}">
                            <span class="sf-deal-badge">${p.discountPercentage}% OFF</span>
                        </c:if>
                        <div class="sf-deal-img-wrap">
                            <c:choose>
                                <c:when test="${not empty p.imageUrl}">
                                    <img src="${pageContext.request.contextPath}${p.imageUrl}" alt="${p.name}" loading="lazy">
                                </c:when>
                                <c:otherwise>
                                    <div class="sf-no-image"><span>No Image</span></div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="sf-deal-info">
                            <div class="sf-deal-brand">${not empty p.brandName ? p.brandName : 'ShopFusion'}</div>
                            <div class="sf-deal-name">${p.name}</div>
                            <div class="sf-deal-pricing">
                                <c:choose>
                                    <c:when test="${p.hasDiscount}">
                                        <span class="sf-deal-price">₹<fmt:formatNumber value="${p.discountPrice}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                        <span class="sf-deal-orig">₹<fmt:formatNumber value="${p.basePrice}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="sf-deal-price">₹<fmt:formatNumber value="${p.basePrice}" minFractionDigits="2" maxFractionDigits="2"/></span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="../common/footer.jsp"/>

</body>
</html>
