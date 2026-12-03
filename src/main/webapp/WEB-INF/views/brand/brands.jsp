<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Featured Brands | ShopFusion — Premium Fashion</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/catalog-pages.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/footer.css">
</head>
<body>

<jsp:include page="../common/header.jsp"/>

<main class="sf-brands-page">
    <div class="sf-brands-header">
        <span class="sf-brands-eyebrow">OUR CURATED LABELS</span>
        <h1 class="sf-brands-title">Iconic Fashion Brands</h1>
        <p class="sf-brands-subtitle">Discover handcrafted collections and luxury designs from world-renowned fashion brands and emerging designers.</p>
    </div>

    <c:choose>
        <c:when test="${empty brands}">
            <div class="sf-catalog-empty">
                <h2>No Brands Available Right Now</h2>
                <p>Our curated brand partners are being updated. Explore all available products in the meantime.</p>
                <a href="${pageContext.request.contextPath}/products" class="sf-catalog-btn">Explore Products</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="sf-brands-grid">
                <c:forEach var="b" items="${brands}">
                    <a href="${pageContext.request.contextPath}/products?brand=${b.id}" class="sf-brand-card">
                        <div class="sf-brand-logo-wrap">
                            <c:choose>
                                <c:when test="${not empty b.logoUrl}">
                                    <img src="${pageContext.request.contextPath}${b.logoUrl}" alt="${b.name}" loading="lazy">
                                </c:when>
                                <c:otherwise>
                                    <span class="sf-brand-logo-text">${not empty b.name ? b.name.substring(0, 1).toUpperCase() : 'B'}</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="sf-brand-name">${b.name}</div>
                        <div class="sf-brand-desc">${not empty b.description ? b.description : 'Explore premium clothing, accessories, and new seasonal releases.'}</div>
                        <span class="sf-brand-cta">
                            <span>Explore Products</span>
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                        </span>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="../common/footer.jsp"/>

</body>
</html>
