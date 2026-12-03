<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Collections Management — ShopFusion Admin</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/admin.css">
</head>
<body class="sf-admin-body">

<jsp:include page="/WEB-INF/views/common/header.jsp" />

<main class="admin-main-container">
    <div class="admin-header-row">
        <div>
            <nav class="admin-breadcrumb" aria-label="Breadcrumb">
                <a href="${pageContext.request.contextPath}/home">Home</a>
                <span class="bc-sep">/</span>
                <a href="${pageContext.request.contextPath}/admin">Admin Portal</a>
                <span class="bc-sep">/</span>
                <span class="bc-current">Collections</span>
            </nav>
            <h1 class="admin-page-title">Curated Collections</h1>
            <p class="admin-page-subtitle">Seasonal and themed collections featured across the store.</p>
        </div>
    </div>

    <jsp:include page="admin-nav.jsp">
        <jsp:param name="activeTab" value="collections"/>
    </jsp:include>

    <c:choose>
        <c:when test="${empty collections}">
            <div class="admin-empty-card">
                <div class="empty-icon">&#128230;</div>
                <h2>No Collections Configured</h2>
                <p>No active seasonal or themed collection records currently exist in the database. New collections created will be shown here.</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="admin-table-card">
                <table class="admin-data-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Banner</th>
                            <th>Name</th>
                            <th>Description</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="col" items="${collections}">
                            <tr>
                                <td>${col.id}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty col.bannerImage}">
                                            <img src="${pageContext.request.contextPath}${col.bannerImage}" alt="${col.name}" style="height: 40px; border-radius: 4px;">
                                        </c:when>
                                        <c:otherwise><span style="color: #94a3b8;">No Image</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td><strong>${col.name}</strong></td>
                                <td style="color: #64748b;">${col.description}</td>
                                <td><span class="status-badge-${col.status.toLowerCase()}">${col.status}</span></td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>

</body>
</html>
