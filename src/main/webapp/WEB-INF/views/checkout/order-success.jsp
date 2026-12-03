<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Order Confirmed | ShopFusion — Premium Fashion</title>

    <!-- Header CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">

    <!-- Checkout CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/checkout.css">
</head>
<body>

<!-- Header -->
<jsp:include page="../common/header.jsp"/>

<main class="sf-checkout-page">
    <div class="sf-checkout-container">

        <div class="sf-success-card">
            <!-- Hero -->
            <div class="sf-success-hero">
                <div class="sf-success-icon-box">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
                        <polyline points="20 6 9 17 4 12"/>
                    </svg>
                </div>
                <h1 class="sf-success-title">Order Successfully Placed!</h1>
                <p class="sf-success-desc">
                    Thank you for choosing ShopFusion. Your order has been placed and is being prepared for shipment.
                </p>

                <div class="sf-order-number-banner">
                    <span>Order Reference:</span>
                    <strong><c:out value="${order.orderNumber}"/></strong>
                </div>
            </div>

            <!-- Details Grid -->
            <div class="sf-success-details-grid">
                <!-- Shipping Address Snapshot -->
                <div class="sf-success-detail-block">
                    <h4>Delivery Address</h4>
                    <p style="font-weight: 600; color: #0f172a; margin-bottom: 4px;">
                        <c:out value="${order.shippingAddress.fullName}"/>
                    </p>
                    <p><c:out value="${order.shippingAddress.formattedAddress}"/></p>
                    <p style="margin-top: 6px; font-size: 13px; color: #64748b;">
                        Phone: <strong style="color: #0f172a;"><c:out value="${order.shippingAddress.phone}"/></strong>
                    </p>
                </div>

                <!-- Order Status & Summary -->
                <div class="sf-success-detail-block">
                    <h4>Order Information</h4>
                    <p>Order Date: <strong><c:out value="${order.formattedCreatedAt}"/></strong></p>
                    <p>Order Status: <span style="background: #e0f2fe; color: #0284c7; padding: 2px 8px; border-radius: 4px; font-size: 12px; font-weight: 700;"><c:out value="${order.orderStatus}"/></span></p>
                    <p style="margin-top: 6px;">Payment Status: 
                        <c:choose>
                            <c:when test="${order.paymentStatus eq 'PAID'}">
                                <span style="background: #ecfdf5; color: #059669; padding: 2px 8px; border-radius: 4px; font-size: 12px; font-weight: 700;">PAID</span>
                                <span style="font-size: 12px; color: #059669; font-weight: 500;">(Online Payment Verified)</span>
                            </c:when>
                            <c:otherwise>
                                <span style="background: #fef3c7; color: #d97706; padding: 2px 8px; border-radius: 4px; font-size: 12px; font-weight: 700;"><c:out value="${order.paymentStatus}"/></span>
                                <span style="font-size: 12px; color: #d97706; font-weight: 500;">(Payment Pending)</span>
                            </c:otherwise>
                        </c:choose>
                    </p>
                    <c:if test="${order.paymentStatus eq 'PENDING'}">
                        <div style="margin-top: 10px;">
                            <a href="${pageContext.request.contextPath}/checkout?orderId=${order.id}" class="sf-btn-place-order" style="text-decoration: none; display: inline-flex; width: auto; padding: 0 18px; height: 38px; font-size: 13px; background: #0284c7; box-shadow: none;">
                                <span>Complete Online Payment</span>
                            </a>
                        </div>
                    </c:if>
                    <p style="margin-top: 8px; font-size: 15px; font-weight: 700; color: #0f172a;">
                        Total Amount: &#8377;<c:out value="${order.formattedTotalAmount}"/>
                    </p>
                </div>
            </div>

            <!-- Ordered Items List -->
            <div class="sf-success-items-list">
                <h3 class="sf-success-items-title">Ordered Items (${order.totalQuantity})</h3>
                <div class="sf-review-items">
                    <c:forEach items="${order.items}" var="item">
                        <div class="sf-review-item">
                            <div class="sf-review-visual">
                                <c:choose>
                                    <c:when test="${not empty item.imageUrl}">
                                        <img src="${pageContext.request.contextPath}${item.imageUrl}" alt="${item.productName}">
                                    </c:when>
                                    <c:otherwise>
                                        <span style="font-size: 10px; color: #94a3b8; font-weight: 700;">SF</span>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                            <div>
                                <c:if test="${not empty item.brandName}">
                                    <div class="sf-review-brand"><c:out value="${item.brandName}"/></div>
                                </c:if>
                                <div class="sf-review-name"><c:out value="${item.productName}"/></div>
                                <div class="sf-review-meta">
                                    <c:if test="${not empty item.size}">Size: <strong><c:out value="${item.size}"/></strong> &bull; </c:if>
                                    <c:if test="${not empty item.color}">Color: <strong><c:out value="${item.color}"/></strong> &bull; </c:if>
                                    <c:if test="${not empty item.sku}">SKU: <c:out value="${item.sku}"/> &bull; </c:if>
                                    Qty: <strong>${item.quantity}</strong> &bull;
                                    Price: &#8377;<c:out value="${item.formattedUnitPrice}"/>
                                </div>
                            </div>
                            <div class="sf-review-total">
                                &#8377;<c:out value="${item.formattedTotalPrice}"/>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <!-- Footer Actions -->
            <div class="sf-success-footer-actions">
                <a href="${pageContext.request.contextPath}/products" class="sf-btn-place-order" style="text-decoration: none; width: auto; padding: 0 32px;">
                    <span>Continue Shopping</span>
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                        <line x1="5" y1="12" x2="19" y2="12"/>
                        <polyline points="12 5 19 12 12 19"/>
                    </svg>
                </a>
            </div>

        </div>

    </div>
</main>

</body>
</html>
