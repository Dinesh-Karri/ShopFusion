<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>Brands Management — ShopFusion Admin</title>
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
                <span class="bc-current">Brands</span>
            </nav>
            <h1 class="admin-page-title">Brands Management</h1>
            <p class="admin-page-subtitle">Manage partner fashion brands and brand visibility across the marketplace.</p>
        </div>
        <div>
            <span class="pending-count-badge">${brands.size()} Brands</span>
        </div>
    </div>

    <jsp:include page="admin-nav.jsp">
        <jsp:param name="activeTab" value="brands"/>
    </jsp:include>

    <div id="adminAlertBox" class="admin-alert" style="display: none;"></div>

    <div class="admin-table-card">
        <table class="admin-data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Logo</th>
                    <th>Brand Name</th>
                    <th>Description</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="b" items="${brands}">
                    <tr>
                        <td><strong>${b.id}</strong></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty b.logoUrl}">
                                    <img src="${pageContext.request.contextPath}${b.logoUrl}" alt="${b.name}" style="height: 36px; max-width: 80px; object-fit: contain;">
                                </c:when>
                                <c:otherwise>
                                    <span style="color: #94a3b8; font-size: 11px;">No Logo</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><strong>${b.name}</strong></td>
                        <td style="color: #64748b; font-size: 13px;">${b.description}</td>
                        <td>
                            <span class="status-badge-${b.status.toLowerCase()}">${b.status}</span>
                        </td>
                        <td>
                            <button type="button" class="btn-action ${b.status == 'ACTIVE' ? 'btn-reject' : 'btn-approve'}"
                                    onclick="toggleBrandStatus(${b.id}, '${b.status == 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'}')">
                                ${b.status == 'ACTIVE' ? 'Deactivate' : 'Activate'}
                            </button>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</main>

<script>
    const csrfToken = document.querySelector('meta[name="csrf-token"]')?.getAttribute("content") || "";
    const contextPath = "${pageContext.request.contextPath}";

    async function toggleBrandStatus(brandId, newStatus) {
        if (!confirm("Are you sure you want to change brand status to " + newStatus + "?")) return;
        try {
            const res = await fetch(contextPath + "/admin/brands/status", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "X-CSRF-Token": csrfToken
                },
                body: new URLSearchParams({ brandId: brandId, status: newStatus, _csrf: csrfToken })
            });
            const data = await res.json();
            if (data.success) {
                showAlert(data.message, "success");
                setTimeout(() => window.location.reload(), 600);
            } else {
                showAlert(data.message || "Failed to update brand", "error");
            }
        } catch (err) {
            showAlert("Network error updating status", "error");
        }
    }

    function showAlert(msg, type) {
        const box = document.getElementById("adminAlertBox");
        box.textContent = msg;
        box.className = "admin-alert " + (type === "success" ? "alert-success" : "alert-error");
        box.style.display = "block";
        window.scrollTo({ top: 0, behavior: "smooth" });
    }
</script>

</body>
</html>
