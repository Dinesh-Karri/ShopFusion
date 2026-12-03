<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<nav class="admin-nav-bar" aria-label="Admin Navigation">
    <a href="${pageContext.request.contextPath}/admin" class="admin-nav-item ${param.activeTab == 'dashboard' ? 'active' : ''}">
        Dashboard
    </a>
    <a href="${pageContext.request.contextPath}/admin/products" class="admin-nav-item ${param.activeTab == 'products' ? 'active' : ''}">
        Products
    </a>
    <a href="${pageContext.request.contextPath}/admin/categories" class="admin-nav-item ${param.activeTab == 'categories' ? 'active' : ''}">
        Categories
    </a>
    <a href="${pageContext.request.contextPath}/admin/brands" class="admin-nav-item ${param.activeTab == 'brands' ? 'active' : ''}">
        Brands
    </a>
    <a href="${pageContext.request.contextPath}/admin/collections" class="admin-nav-item ${param.activeTab == 'collections' ? 'active' : ''}">
        Collections
    </a>
    <a href="${pageContext.request.contextPath}/admin/inventory" class="admin-nav-item ${param.activeTab == 'inventory' ? 'active' : ''}">
        Inventory
    </a>
    <a href="${pageContext.request.contextPath}/admin/orders" class="admin-nav-item ${param.activeTab == 'orders' ? 'active' : ''}">
        Orders
    </a>
    <a href="${pageContext.request.contextPath}/admin/reviews" class="admin-nav-item ${param.activeTab == 'reviews' ? 'active' : ''}">
        Reviews Moderation
    </a>
</nav>
