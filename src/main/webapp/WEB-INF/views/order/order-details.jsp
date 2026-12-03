<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Order Details #<c:out value="${order.orderNumber}"/> — ShopFusion</title>

    <!-- Google Fonts -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">

    <!-- Hosted Official Razorpay Script (for retry payment) -->
    <script src="https://checkout.razorpay.com/v1/checkout.js"></script>

    <!-- CSRF Token Meta Tag -->
    <meta name="csrf-token" content="<%= com.shopfusion.util.CsrfUtil.getOrCreateToken(request.getSession()) %>">

    <!-- CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/orders.css">
</head>
<body>

    <!-- Header Navigation -->
    <jsp:include page="/WEB-INF/views/common/header.jsp" />

    <main class="sf-orders-page">
        <div class="sf-orders-container">

            <!-- Back Link -->
            <a href="${pageContext.request.contextPath}/orders" class="sf-back-link">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M19 12H5M12 19l-7-7 7-7"/>
                </svg>
                Back to My Orders
            </a>

            <!-- Page Title Card -->
            <div class="sf-card" style="margin-bottom: 24px;">
                <div class="sf-page-header" style="margin-bottom: 0;">
                    <div>
                        <h1 style="font-size: 22px; font-weight: 700; margin: 0 0 4px 0;">
                            Order #<c:out value="${order.orderNumber}"/>
                        </h1>
                        <p class="sf-page-subtitle">
                            Placed on <c:out value="${order.formattedCreatedAt}"/>
                        </p>
                    </div>

                    <div class="sf-order-badges">
                        <!-- Order Status Badge -->
                        <c:choose>
                            <c:when test="${order.orderStatus eq 'PLACED'}">
                                <span class="sf-badge badge-placed" id="orderStatusBadge">● Order Placed</span>
                            </c:when>
                            <c:when test="${order.orderStatus eq 'CONFIRMED'}">
                                <span class="sf-badge badge-confirmed" id="orderStatusBadge">✓ Confirmed</span>
                            </c:when>
                            <c:when test="${order.orderStatus eq 'PROCESSING'}">
                                <span class="sf-badge badge-processing" id="orderStatusBadge">⚙ Processing</span>
                            </c:when>
                            <c:when test="${order.orderStatus eq 'SHIPPED'}">
                                <span class="sf-badge badge-shipped" id="orderStatusBadge">🚚 Shipped</span>
                            </c:when>
                            <c:when test="${order.orderStatus eq 'DELIVERED'}">
                                <span class="sf-badge badge-delivered" id="orderStatusBadge">✓ Delivered</span>
                            </c:when>
                            <c:when test="${order.orderStatus eq 'CANCELLED'}">
                                <span class="sf-badge badge-cancelled" id="orderStatusBadge">✕ Cancelled</span>
                            </c:when>
                            <c:otherwise>
                                <span class="sf-badge" id="orderStatusBadge"><c:out value="${order.orderStatus}"/></span>
                            </c:otherwise>
                        </c:choose>

                        <!-- Payment Status Badge -->
                        <c:choose>
                            <c:when test="${order.paymentStatus eq 'PAID'}">
                                <span class="sf-badge badge-paid" id="paymentStatusBadge">Payment Successful</span>
                            </c:when>
                            <c:when test="${order.paymentStatus eq 'PENDING'}">
                                <span class="sf-badge badge-pending" id="paymentStatusBadge">Payment Pending</span>
                            </c:when>
                            <c:when test="${order.paymentStatus eq 'REFUNDED'}">
                                <span class="sf-badge badge-refunded" id="paymentStatusBadge">Payment Refunded</span>
                            </c:when>
                            <c:when test="${order.paymentStatus eq 'FAILED'}">
                                <span class="sf-badge badge-failed" id="paymentStatusBadge">Payment Failed</span>
                            </c:when>
                        </c:choose>
                    </div>
                </div>
            </div>

            <!-- Order Timeline Tracker -->
            <div class="sf-card">
                <h2 class="sf-card-title">Order Status Timeline</h2>
                <div class="sf-timeline-container">
                    <c:choose>
                        <c:when test="${order.orderStatus eq 'CANCELLED'}">
                            <!-- Cancelled Order Timeline -->
                            <div class="sf-timeline" style="max-width: 360px; margin: 0 auto;">
                                <div class="sf-timeline-step completed">
                                    <div class="sf-timeline-dot">✓</div>
                                    <div class="sf-timeline-label">Placed</div>
                                </div>
                                <div class="sf-timeline-step cancelled-step">
                                    <div class="sf-timeline-dot">✕</div>
                                    <div class="sf-timeline-label">Cancelled</div>
                                </div>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <!-- Standard Sequential Timeline -->
                            <div class="sf-timeline">
                                <!-- Step 1: PLACED -->
                                <div class="sf-timeline-step ${order.orderStatus eq 'PLACED' ? 'current' : 'completed'}">
                                    <div class="sf-timeline-dot">${order.orderStatus eq 'PLACED' ? '●' : '✓'}</div>
                                    <div class="sf-timeline-label">Placed</div>
                                </div>

                                <!-- Step 2: CONFIRMED -->
                                <c:set var="isConfirmedOrLater" value="${order.orderStatus eq 'CONFIRMED' or order.orderStatus eq 'PROCESSING' or order.orderStatus eq 'SHIPPED' or order.orderStatus eq 'DELIVERED'}"/>
                                <div class="sf-timeline-step ${order.orderStatus eq 'CONFIRMED' ? 'current' : (isConfirmedOrLater ? 'completed' : '')}">
                                    <div class="sf-timeline-dot">${order.orderStatus eq 'CONFIRMED' ? '●' : (isConfirmedOrLater ? '✓' : '2')}</div>
                                    <div class="sf-timeline-label">Confirmed</div>
                                </div>

                                <!-- Step 3: PROCESSING -->
                                <c:set var="isProcessingOrLater" value="${order.orderStatus eq 'PROCESSING' or order.orderStatus eq 'SHIPPED' or order.orderStatus eq 'DELIVERED'}"/>
                                <div class="sf-timeline-step ${order.orderStatus eq 'PROCESSING' ? 'current' : (isProcessingOrLater ? 'completed' : '')}">
                                    <div class="sf-timeline-dot">${order.orderStatus eq 'PROCESSING' ? '●' : (isProcessingOrLater ? '✓' : '3')}</div>
                                    <div class="sf-timeline-label">Processing</div>
                                </div>

                                <!-- Step 4: SHIPPED -->
                                <c:set var="isShippedOrLater" value="${order.orderStatus eq 'SHIPPED' or order.orderStatus eq 'DELIVERED'}"/>
                                <div class="sf-timeline-step ${order.orderStatus eq 'SHIPPED' ? 'current' : (isShippedOrLater ? 'completed' : '')}">
                                    <div class="sf-timeline-dot">${order.orderStatus eq 'SHIPPED' ? '●' : (isShippedOrLater ? '✓' : '4')}</div>
                                    <div class="sf-timeline-label">Shipped</div>
                                </div>

                                <!-- Step 5: DELIVERED -->
                                <div class="sf-timeline-step ${order.orderStatus eq 'DELIVERED' ? 'completed' : ''}">
                                    <div class="sf-timeline-dot">${order.orderStatus eq 'DELIVERED' ? '✓' : '5'}</div>
                                    <div class="sf-timeline-label">Delivered</div>
                                </div>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>

            <!-- Details 2-Column Grid -->
            <div class="sf-details-grid">

                <!-- Left Column: Items List -->
                <div>
                    <div class="sf-card">
                        <h2 class="sf-card-title">Order Items (<c:out value="${order.items.size()}"/>)</h2>
                        <div class="sf-items-table-wrap">
                        <table class="sf-items-table">
                            <thead>
                                <tr>
                                    <th>Item</th>
                                    <th>Price</th>
                                    <th style="text-align: center;">Qty</th>
                                    <th style="text-align: right;">Total</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${order.items}">
                                    <c:set var="resolvedItemImg" value="${not empty item.imageUrl ? (item.imageUrl.startsWith('http') ? item.imageUrl : pageContext.request.contextPath.concat(item.imageUrl)) : pageContext.request.contextPath.concat('/images/product-placeholder.png')}"/>
                                    <tr>
                                        <td data-label="Item">
                                            <div class="sf-item-cell">
                                                <img src="${resolvedItemImg}"
                                                     alt="<c:out value='${item.productName}'/>"
                                                     class="sf-item-img"
                                                     onerror="this.src='https://placehold.co/120x120/f1f5f9/64748b?text=Item'" />
                                                <div>
                                                    <div class="sf-item-info-name"><c:out value="${item.productName}"/></div>
                                                    <div class="sf-item-sku">SKU: <c:out value="${item.sku}"/></div>
                                                    <div class="sf-item-var-meta">
                                                        <c:if test="${not empty item.size}">Size: <c:out value="${item.size}"/></c:if>
                                                        <c:if test="${not empty item.color}"> • Color: <c:out value="${item.color}"/></c:if>
                                                    </div>
                                                </div>
                                            </div>
                                        </td>
                                        <td data-label="Price" style="font-weight: 500;">₹<c:out value="${item.unitPrice}"/></td>
                                        <td data-label="Qty" style="text-align: center; font-weight: 600;"><c:out value="${item.quantity}"/></td>
                                        <td data-label="Total" style="text-align: right; font-weight: 700;">₹<c:out value="${item.totalPrice}"/></td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                        </div>
                    </div>

                    <!-- Actions Card (Cancel / Retry) -->
                    <div class="sf-card" id="actionsCard">
                        <h2 class="sf-card-title">Order Actions</h2>
                        <div style="display: flex; gap: 14px; flex-wrap: wrap; align-items: center;">
                            <!-- Retry Payment CTA -->
                            <c:if test="${isPayable}">
                                <button type="button" class="sf-btn sf-btn-primary" id="retryPaymentBtn" onclick="initiatePaymentRetry()">
                                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                                        <rect x="2" y="5" width="20" height="14" rx="2"/>
                                        <line x1="2" y1="10" x2="22" y2="10"/>
                                    </svg>
                                    Retry Payment (₹<c:out value="${order.formattedTotalAmount}"/>)
                                </button>
                            </c:if>

                            <!-- Cancel Order CTA -->
                            <c:if test="${isCancellable}">
                                <button type="button" class="sf-btn sf-btn-danger" id="cancelOrderBtn" onclick="openCancelModal()">
                                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                                        <circle cx="12" cy="12" r="10"/>
                                        <line x1="15" y1="9" x2="9" y2="15"/>
                                        <line x1="9" y1="9" x2="15" y2="15"/>
                                    </svg>
                                    Cancel Order
                                </button>
                            </c:if>

                            <c:if test="${not isPayable and not isCancellable}">
                                <span style="font-size: 14px; color: var(--sf-text-muted);">
                                    No actions available for this order in its current status.
                                </span>
                            </c:if>
                        </div>
                    </div>
                </div>

                <!-- Right Column: Shipping Address & Price Summary -->
                <div>
                    <!-- Shipping Address Snapshot -->
                    <div class="sf-card">
                        <h2 class="sf-card-title">
                            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2">
                                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
                                <circle cx="12" cy="10" r="3"/>
                            </svg>
                            Delivery Address Snapshot
                        </h2>
                        <c:choose>
                            <c:when test="${not empty order.shippingAddress}">
                                <div class="sf-address-box">
                                    <div class="sf-address-name"><c:out value="${order.shippingAddress.fullName}"/></div>
                                    <div><c:out value="${order.shippingAddress.addressLine1}"/></div>
                                    <c:if test="${not empty order.shippingAddress.addressLine2}">
                                        <div><c:out value="${order.shippingAddress.addressLine2}"/></div>
                                    </c:if>
                                    <div><c:out value="${order.shippingAddress.city}"/>, <c:out value="${order.shippingAddress.state}"/> — <c:out value="${order.shippingAddress.pincode}"/></div>
                                    <div><c:out value="${order.shippingAddress.country}"/></div>
                                    <div class="sf-address-phone">Phone: <c:out value="${order.shippingAddress.phone}"/></div>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <p style="color: var(--sf-text-muted); font-size: 14px;">Address snapshot not recorded.</p>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <!-- Price Summary Card -->
                    <div class="sf-card">
                        <h2 class="sf-card-title">Payment Summary</h2>
                        <div class="sf-summary-row">
                            <span>Subtotal</span>
                            <span>₹<c:out value="${order.formattedSubtotal}"/></span>
                        </div>
                        <div class="sf-summary-row">
                            <span>Discount</span>
                            <span style="color: var(--sf-success);">-₹<fmt:formatNumber value="${not empty order.discountAmount ? order.discountAmount : 0}" type="number" minFractionDigits="2" maxFractionDigits="2"/></span>
                        </div>
                        <div class="sf-summary-row">
                            <span>Shipping</span>
                            <span>
                                <c:choose>
                                    <c:when test="${empty order.shippingAmount or order.shippingAmount == 0}">FREE</c:when>
                                    <c:otherwise>₹<fmt:formatNumber value="${order.shippingAmount}" type="number" minFractionDigits="2" maxFractionDigits="2"/></c:otherwise>
                                </c:choose>
                            </span>
                        </div>
                        <div class="sf-summary-row">
                            <span>Estimated Tax</span>
                            <span>₹<fmt:formatNumber value="${not empty order.taxAmount ? order.taxAmount : 0}" type="number" minFractionDigits="2" maxFractionDigits="2"/></span>
                        </div>
                        <div class="sf-summary-row total">
                            <span>Total Paid / Payable</span>
                            <span>₹<c:out value="${order.formattedTotalAmount}"/></span>
                        </div>
                    </div>
                </div>

            </div>

        </div>
    </main>

    <!-- =====================================================
         CANCEL ORDER MODAL
         ===================================================== -->
    <div class="sf-modal-overlay" id="cancelModal">
        <div class="sf-modal-box">
            <h3 class="sf-modal-title">Cancel Order #<c:out value="${order.orderNumber}"/>?</h3>
            <p class="sf-modal-text">
                Are you sure you want to cancel this order?
                <c:if test="${order.paymentStatus eq 'PAID'}">
                    A refund of <strong>₹<c:out value="${order.formattedTotalAmount}"/></strong> will be initiated back to your original payment method.
                </c:if>
                <c:if test="${order.paymentStatus eq 'PENDING'}">
                    Any reserved items will be released back to our inventory immediately.
                </c:if>
            </p>

            <div class="sf-form-group">
                <label for="cancelReason">Reason for cancellation (optional):</label>
                <textarea id="cancelReason" class="sf-form-textarea" rows="3" placeholder="Please let us know why you are cancelling..."></textarea>
            </div>

            <div id="cancelModalError" style="color: var(--sf-accent-red); font-size: 13px; margin-bottom: 12px; display: none;"></div>

            <div class="sf-modal-actions">
                <button type="button" class="sf-btn sf-btn-outline" onclick="closeCancelModal()" id="closeModalBtn">Keep Order</button>
                <button type="button" class="sf-btn sf-btn-danger" onclick="submitCancellation()" id="confirmCancelBtn">Confirm Cancellation</button>
            </div>
        </div>
    </div>

    <!-- =====================================================
         CLIENT JAVASCRIPT: CANCELLATION & PAYMENT RETRY
         ===================================================== -->
    <script>
        const contextPath = '${pageContext.request.contextPath}';
        const currentOrderId = ${order.id};

        function getCsrfToken() {
            var meta = document.querySelector('meta[name="csrf-token"]');
            return meta ? meta.getAttribute('content') : '';
        }

        // Cancellation Modal Handlers
        function openCancelModal() {
            document.getElementById('cancelModal').classList.add('active');
            document.getElementById('cancelModalError').style.display = 'none';
        }

        function closeCancelModal() {
            document.getElementById('cancelModal').classList.remove('active');
        }

        async function submitCancellation() {
            const btn = document.getElementById('confirmCancelBtn');
            const errorDiv = document.getElementById('cancelModalError');
            const reason = document.getElementById('cancelReason').value;

            btn.disabled = true;
            btn.textContent = 'Cancelling...';
            errorDiv.style.display = 'none';

            try {
                const params = new URLSearchParams();
                params.append('orderId', currentOrderId);
                params.append('reason', reason);

                const response = await fetch(contextPath + '/order/cancel', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8',
                        'X-CSRF-Token': getCsrfToken()
                    },
                    body: params.toString()
                });

                const data = await response.json();

                if (response.ok && data.success) {
                    closeCancelModal();
                    alert(data.message || 'Order cancelled successfully.');
                    window.location.reload();
                } else {
                    errorDiv.textContent = data.message || 'Failed to cancel order. Please try again.';
                    errorDiv.style.display = 'block';
                    btn.disabled = false;
                    btn.textContent = 'Confirm Cancellation';
                }
            } catch (err) {
                errorDiv.textContent = 'A network error occurred. Please try again.';
                errorDiv.style.display = 'block';
                btn.disabled = false;
                btn.textContent = 'Confirm Cancellation';
            }
        }

        // Payment Retry Handler (using Razorpay Checkout)
        async function initiatePaymentRetry() {
            const btn = document.getElementById('retryPaymentBtn');
            if (btn) {
                btn.disabled = true;
                btn.textContent = 'Initiating Gateway...';
            }

            try {
                const params = new URLSearchParams();
                params.append('orderId', currentOrderId);

                const createResp = await fetch(contextPath + '/payment/create-order', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8',
                        'X-CSRF-Token': getCsrfToken()
                    },
                    body: params.toString()
                });

                const createData = await createResp.json();

                if (!createResp.ok || !createData.success) {
                    alert(createData.message || 'Failed to initialize payment gateway.');
                    if (btn) {
                        btn.disabled = false;
                        btn.textContent = 'Retry Payment';
                    }
                    return;
                }

                // Launch Hosted Razorpay Checkout
                const options = {
                    key: createData.keyId,
                    amount: createData.amount,
                    currency: createData.currency || 'INR',
                    name: 'ShopFusion',
                    description: 'Order #' + createData.orderNumber,
                    order_id: createData.razorpayOrderId,
                    theme: { color: '#111827' },
                    handler: async function (paymentResponse) {
                        try {
                            const verifyParams = new URLSearchParams();
                            verifyParams.append('orderId', currentOrderId);
                            verifyParams.append('razorpay_order_id', paymentResponse.razorpay_order_id);
                            verifyParams.append('razorpay_payment_id', paymentResponse.razorpay_payment_id);
                            verifyParams.append('razorpay_signature', paymentResponse.razorpay_signature);

                            const verifyResp = await fetch(contextPath + '/payment/verify', {
                                method: 'POST',
                                headers: {
                                    'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8',
                                    'X-CSRF-Token': getCsrfToken()
                                },
                                body: verifyParams.toString()
                            });

                            const verifyData = await verifyResp.json();

                            if (verifyResp.ok && verifyData.success) {
                                window.location.href = contextPath + '/order/success?orderNumber=' + encodeURIComponent(createData.orderNumber);
                            } else {
                                alert(verifyData.message || 'Payment verification failed.');
                                window.location.reload();
                            }
                        } catch (err) {
                            alert('An error occurred while verifying your payment. Please refresh the page.');
                            window.location.reload();
                        }
                    },
                    modal: {
                        ondismiss: function () {
                            if (btn) {
                                btn.disabled = false;
                                btn.textContent = 'Retry Payment';
                            }
                        }
                    }
                };

                const rzp = new Razorpay(options);
                rzp.open();

            } catch (err) {
                alert('A network error occurred while connecting to the payment service.');
                if (btn) {
                    btn.disabled = false;
                    btn.textContent = 'Retry Payment';
                }
            }
        }
    </script>

</body>
</html>
