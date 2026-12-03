<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle}"/> | ShopFusion</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/catalog-pages.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/footer.css">
</head>
<body>

<jsp:include page="../common/header.jsp"/>

<main class="sf-info-page">
    <div class="sf-info-header">
        <span class="sf-info-eyebrow"><c:out value="${pageEyebrow}"/></span>
        <h1 class="sf-info-title"><c:out value="${pageTitle}"/></h1>
        <p class="sf-info-subtitle"><c:out value="${pageSubtitle}"/></p>
    </div>

    <div class="sf-info-card">
        <c:forEach var="sec" items="${pageSections}">
            <section class="sf-info-section">
                <h2><c:out value="${sec.heading}"/></h2>
                <p><c:out value="${sec.body}"/></p>
            </section>
        </c:forEach>
    </div>
</main>

<jsp:include page="../common/footer.jsp"/>

</body>
</html>
