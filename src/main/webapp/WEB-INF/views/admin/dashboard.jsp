<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>Admin Dashboard — ShopFusion</title>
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
                <span class="bc-current">Admin Portal</span>
                <span class="bc-sep">/</span>
                <span class="bc-current">Dashboard</span>
            </nav>
            <h1 class="admin-page-title">Executive Dashboard</h1>
            <p class="admin-page-subtitle">Real-time business performance, inventory alerts, orders, and system audit trail.</p>
        </div>
    </div>

    <jsp:include page="admin-nav.jsp">
        <jsp:param name="activeTab" value="dashboard"/>
    </jsp:include>

    <!-- KPI Grid -->
    <div class="admin-kpi-grid">
        <div class="admin-kpi-card">
            <div class="admin-kpi-title">Total Revenue</div>
            <div class="admin-kpi-value">₹<fmt:formatNumber value="${metrics.totalRevenue}" minFractionDigits="2" maxFractionDigits="2"/></div>
            <div class="admin-kpi-sub">Excluding cancelled/failed orders</div>
        </div>

        <div class="admin-kpi-card">
            <div class="admin-kpi-title">Total Orders</div>
            <div class="admin-kpi-value">${metrics.totalOrders}</div>
            <div class="admin-kpi-sub">Lifetime orders placed</div>
        </div>

        <div class="admin-kpi-card">
            <div class="admin-kpi-title">Live Products</div>
            <div class="admin-kpi-value">${metrics.totalProducts}</div>
            <div class="admin-kpi-sub">Catalog products</div>
        </div>

        <div class="admin-kpi-card">
            <div class="admin-kpi-title">Out of Stock</div>
            <div class="admin-kpi-value" style="${metrics.outOfStockCount > 0 ? 'color: #dc2626;' : ''}">${metrics.outOfStockCount}</div>
            <div class="admin-kpi-sub">Products requiring restock</div>
        </div>

        <div class="admin-kpi-card">
            <div class="admin-kpi-title">Pending Reviews</div>
            <div class="admin-kpi-value" style="${metrics.pendingReviewsCount > 0 ? 'color: #d97706;' : ''}">
                <a href="${pageContext.request.contextPath}/admin/reviews" style="text-decoration: none; color: inherit;">
                    ${metrics.pendingReviewsCount}
                </a>
            </div>
            <div class="admin-kpi-sub">Awaiting moderation</div>
        </div>

        <div class="admin-kpi-card">
            <div class="admin-kpi-title">Registered Users</div>
            <div class="admin-kpi-value">${metrics.totalUsersCount}</div>
            <div class="admin-kpi-sub">Customers & administrators</div>
        </div>
    </div>

    <!-- Recent Orders & Activity Logs -->
    <div class="admin-dashboard-two-col">
        <!-- Recent Orders -->
        <div class="admin-table-card">
            <div style="padding: 16px 20px; border-bottom: 1px solid #e2e8f0; display: flex; justify-content: space-between; align-items: center;">
                <h3 style="margin: 0; font-size: 16px; font-weight: 700; color: #0f172a;">Recent Orders</h3>
                <a href="${pageContext.request.contextPath}/admin/orders" style="font-size: 12px; font-weight: 600; color: #c45f68; text-decoration: none;">View All &rarr;</a>
            </div>
            <c:choose>
                <c:when test="${empty recentOrders}">
                    <div style="padding: 24px; text-align: center; color: #64748b;">No recent orders recorded.</div>
                </c:when>
                <c:otherwise>
                    <table class="admin-data-table">
                        <thead>
                            <tr>
                                <th>Order #</th>
                                <th>Total</th>
                                <th>Status</th>
                                <th>Date</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="ord" items="${recentOrders}">
                                <tr>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/admin/orders" style="font-weight: 600; color: #0f172a; text-decoration: none;">
                                            ${ord.orderNumber}
                                        </a>
                                    </td>
                                    <td>₹<fmt:formatNumber value="${ord.totalAmount}" minFractionDigits="2"/></td>
                                    <td>
                                        <span class="status-badge-${ord.orderStatus.toLowerCase()}">${ord.orderStatus}</span>
                                    </td>
                                    <td style="font-size: 12px; color: #64748b;">
                                        <fmt:parseDate value="${ord.createdAt}" pattern="yyyy-MM-dd'T'HH:mm" var="parsedDate" type="both"/>
                                        ${ord.createdAt}
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </div>

        <!-- Audit Activity Log -->
        <div class="admin-table-card">
            <div style="padding: 16px 20px; border-bottom: 1px solid #e2e8f0;">
                <h3 style="margin: 0; font-size: 16px; font-weight: 700; color: #0f172a;">Administrative Audit Trail</h3>
            </div>
            <c:choose>
                <c:when test="${empty recentLogs}">
                    <div style="padding: 24px; text-align: center; color: #64748b;">No administrative actions logged yet.</div>
                </c:when>
                <c:otherwise>
                    <div style="padding: 12px 16px; max-height: 380px; overflow-y: auto;">
                        <c:forEach var="log" items="${recentLogs}">
                            <div style="padding: 10px 0; border-bottom: 1px solid #f1f5f9; font-size: 12px;">
                                <div style="display: flex; justify-content: space-between; margin-bottom: 2px;">
                                    <span style="font-weight: 700; color: #0f172a;">${log.action}</span>
                                    <span style="color: #94a3b8;"><fmt:formatDate value="${log.createdAt}" pattern="MMM dd, HH:mm"/></span>
                                </div>
                                <div style="color: #475569;">${log.description}</div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</main>

</body>
</html>
