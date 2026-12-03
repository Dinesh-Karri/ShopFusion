<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>Categories Management — ShopFusion Admin</title>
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
                <span class="bc-current">Categories</span>
            </nav>
            <h1 class="admin-page-title">Categories Management</h1>
            <p class="admin-page-subtitle">Manage taxonomy, active visibility in navigation, and category images.</p>
        </div>
        <div>
            <span class="pending-count-badge">${categories.size()} Categories</span>
        </div>
    </div>

    <jsp:include page="admin-nav.jsp">
        <jsp:param name="activeTab" value="categories"/>
    </jsp:include>

    <div id="adminAlertBox" class="admin-alert" style="display: none;"></div>

    <div class="admin-table-card">
        <table class="admin-data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Image</th>
                    <th>Category Name</th>
                    <th>Slug</th>
                    <th>Description</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="c" items="${categories}">
                    <tr>
                        <td><strong>${c.id}</strong></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty c.imageUrl}">
                                    <img src="${pageContext.request.contextPath}${c.imageUrl}" alt="${c.name}" style="width: 44px; height: 44px; object-fit: contain; border-radius: 6px; border: 1px solid #e2e8f0;">
                                </c:when>
                                <c:otherwise>
                                    <div style="width: 44px; height: 44px; background: #f1f5f9; border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 10px; color: #94a3b8;">No Img</div>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><strong>${c.name}</strong></td>
                        <td><code>${c.slug}</code></td>
                        <td style="color: #64748b; font-size: 13px;">${c.description}</td>
                        <td>
                            <span class="status-badge-${c.status.toLowerCase()}">${c.status}</span>
                        </td>
                        <td>
                            <button type="button" class="btn-action ${c.status == 'ACTIVE' ? 'btn-reject' : 'btn-approve'}"
                                    onclick="toggleCategoryStatus(${c.id}, '${c.status == 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'}')">
                                ${c.status == 'ACTIVE' ? 'Deactivate' : 'Activate'}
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

    async function toggleCategoryStatus(categoryId, newStatus) {
        if (!confirm("Are you sure you want to change status to " + newStatus + "?")) return;
        try {
            const res = await fetch(contextPath + "/admin/categories/status", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "X-CSRF-Token": csrfToken
                },
                body: new URLSearchParams({ categoryId: categoryId, status: newStatus, _csrf: csrfToken })
            });
            const data = await res.json();
            if (data.success) {
                showAlert(data.message, "success");
                setTimeout(() => window.location.reload(), 600);
            } else {
                showAlert(data.message || "Failed to update category", "error");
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
