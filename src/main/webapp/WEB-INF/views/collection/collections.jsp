<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Curated Collections | ShopFusion — Premium Fashion</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/catalog-pages.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/footer.css">
</head>
<body>

<jsp:include page="../common/header.jsp"/>

<main class="sf-coll-page">
    <div class="sf-coll-header">
        <span class="sf-coll-eyebrow">CURATED LOOKBOOKS</span>
        <h1 class="sf-coll-title">Signature Collections</h1>
        <p class="sf-coll-subtitle">Explore designer wardrobe edits, runway inspirations, and seasonal capsules crafted for timeless elegance.</p>
    </div>

    <c:choose>
        <c:when test="${empty featuredCollections}">
            <div class="sf-catalog-empty">
                <h2>No Collections Available Yet</h2>
                <p>New seasonal lookbooks are on the way. Browse our full catalog for the latest arrivals.</p>
                <a href="${pageContext.request.contextPath}/products" class="sf-catalog-btn">Shop All Products</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="sf-coll-grid">
                <c:forEach var="col" items="${featuredCollections}">
                    <a href="${pageContext.request.contextPath}/products" class="sf-coll-card">
                        <div class="sf-coll-img-wrap">
                            <c:choose>
                                <c:when test="${not empty col.bannerImage}">
                                    <img src="${pageContext.request.contextPath}${col.bannerImage}" alt="${col.name}" loading="lazy">
                                </c:when>
                                <c:otherwise>
                                    <img src="${pageContext.request.contextPath}/images/banners/hero-01.png" alt="${col.name}" loading="lazy">
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="sf-coll-info">
                            <div class="sf-coll-name">${col.name}</div>
                            <div class="sf-coll-desc">${not empty col.description ? col.description : 'Elevate your seasonal looks with premium textures and tailored silhouettes.'}</div>
                            <span class="sf-coll-cta">
                                <span>Shop This Collection</span>
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="5" y1="12" x2="19" y2="12"></line><polyline points="12 5 19 12 12 19"></polyline></svg>
                            </span>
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
