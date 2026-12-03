<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Orders — ShopFusion</title>

    <!-- Google Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">

    <!-- CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/orders.css">
</head>
<body>

    <!-- Header Navigation -->
    <jsp:include page="/WEB-INF/views/common/header.jsp" />

    <main class="sf-orders-page">
        <div class="sf-orders-container">

            <!-- Page Header -->
            <div class="sf-page-header">
                <div class="sf-page-title-group">
                    <h1>My Orders</h1>
                    <p class="sf-page-subtitle">Track and manage your recent purchases and view detailed receipts.</p>
                </div>
            </div>

            <!-- Orders Content -->
            <c:choose>
                <c:when test="${empty orders}">
                    <div class="sf-empty-orders">
                        <svg class="sf-empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                            <path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/>
                            <line x1="3" y1="6" x2="21" y2="6"/>
                            <path d="M16 10a4 4 0 0 1-8 0"/>
                        </svg>
                        <h2 class="sf-empty-title">You have no orders yet</h2>
                        <p class="sf-empty-text">When you make a purchase, your orders and real-time delivery status will appear here.</p>
                        <a href="${pageContext.request.contextPath}/products" class="sf-btn sf-btn-primary">
                            Explore Collections
                        </a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="sf-orders-list">
                        <c:forEach var="order" items="${orders}">
                            <div class="sf-order-card">

                                <!-- Order Card Header -->
                                <div class="sf-order-card-header">
                                    <div class="sf-order-meta-group">
                                        <div class="sf-order-meta-item">
                                            <span class="sf-meta-label">Order Placed</span>
                                            <span class="sf-meta-val"><c:out value="${order.formattedCreatedAt}"/></span>
                                        </div>
                                        <div class="sf-order-meta-item">
                                            <span class="sf-meta-label">Order Number</span>
                                            <span class="sf-meta-val">#<c:out value="${order.orderNumber}"/></span>
                                        </div>
                                        <div class="sf-order-meta-item">
                                            <span class="sf-meta-label">Total Amount</span>
                                            <span class="sf-meta-val">₹<c:out value="${order.formattedTotalAmount}"/></span>
                                        </div>
                                    </div>

                                    <div class="sf-order-badges">
                                        <!-- Order Status Badge -->
                                        <c:choose>
                                            <c:when test="${order.orderStatus eq 'PLACED'}">
                                                <span class="sf-badge badge-placed">● Order Placed</span>
                                            </c:when>
                                            <c:when test="${order.orderStatus eq 'CONFIRMED'}">
                                                <span class="sf-badge badge-confirmed">✓ Confirmed</span>
                                            </c:when>
                                            <c:when test="${order.orderStatus eq 'PROCESSING'}">
                                                <span class="sf-badge badge-processing">⚙ Processing</span>
                                            </c:when>
                                            <c:when test="${order.orderStatus eq 'SHIPPED'}">
                                                <span class="sf-badge badge-shipped">🚚 Shipped</span>
                                            </c:when>
                                            <c:when test="${order.orderStatus eq 'DELIVERED'}">
                                                <span class="sf-badge badge-delivered">✓ Delivered</span>
                                            </c:when>
                                            <c:when test="${order.orderStatus eq 'CANCELLED'}">
                                                <span class="sf-badge badge-cancelled">✕ Cancelled</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="sf-badge"><c:out value="${order.orderStatus}"/></span>
                                            </c:otherwise>
                                        </c:choose>

                                        <!-- Payment Status Badge -->
                                        <c:choose>
                                            <c:when test="${order.paymentStatus eq 'PAID'}">
                                                <span class="sf-badge badge-paid">Paid</span>
                                            </c:when>
                                            <c:when test="${order.paymentStatus eq 'PENDING'}">
                                                <span class="sf-badge badge-pending">Payment Pending</span>
                                            </c:when>
                                            <c:when test="${order.paymentStatus eq 'REFUNDED'}">
                                                <span class="sf-badge badge-refunded">Refunded</span>
                                            </c:when>
                                            <c:when test="${order.paymentStatus eq 'FAILED'}">
                                                <span class="sf-badge badge-failed">Payment Failed</span>
                                            </c:when>
                                        </c:choose>
                                    </div>
                                </div>

                                <!-- Order Card Body (Items preview) -->
                                <div class="sf-order-card-body">
                                    <div class="sf-order-items-preview">
                                        <c:choose>
                                            <c:when test="${not empty order.items}">
                                                <c:set var="firstItem" value="${order.items[0]}"/>
                                                <c:set var="resolvedFirstImg" value="${not empty firstItem.imageUrl ? (firstItem.imageUrl.startsWith('http') ? firstItem.imageUrl : pageContext.request.contextPath.concat(firstItem.imageUrl)) : pageContext.request.contextPath.concat('/images/product-placeholder.png')}"/>
                                                <img src="${resolvedFirstImg}"
                                                     alt="<c:out value='${firstItem.productName}'/>"
                                                     class="sf-preview-thumb"
                                                     onerror="this.src='https://placehold.co/120x120/f1f5f9/64748b?text=Item'" />
                                                <div class="sf-preview-details">
                                                    <span class="sf-preview-name"><c:out value="${firstItem.productName}"/></span>
                                                    <span class="sf-preview-meta">
                                                        Qty: <c:out value="${firstItem.quantity}"/>
                                                        <c:if test="${not empty firstItem.size}"> • Size: <c:out value="${firstItem.size}"/></c:if>
                                                        <c:if test="${not empty firstItem.color}"> • Color: <c:out value="${firstItem.color}"/></c:if>
                                                    </span>
                                                    <c:if test="${order.items.size() > 1}">
                                                        <span class="sf-preview-meta" style="color: var(--sf-primary); font-weight: 600;">
                                                            + <c:out value="${order.items.size() - 1}"/> more item(s)
                                                        </span>
                                                    </c:if>
                                                </div>
                                            </c:when>
                                            <c:otherwise>
                                                <div class="sf-preview-details">
                                                    <span class="sf-preview-name">Order Items</span>
                                                    <span class="sf-preview-meta">Total Quantity: <c:out value="${order.totalQuantity}"/></span>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <div class="sf-order-card-actions">
                                        <c:if test="${order.orderStatus eq 'PLACED' and order.paymentStatus eq 'PENDING'}">
                                            <a href="${pageContext.request.contextPath}/order/details?id=${order.id}" class="sf-btn sf-btn-primary">
                                                Retry Payment
                                            </a>
                                        </c:if>
                                        <a href="${pageContext.request.contextPath}/order/details?id=${order.id}" class="sf-btn sf-btn-outline">
                                            View Details
                                        </a>
                                    </div>
                                </div>

                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>

        </div>
    </main>

</body>
</html>
