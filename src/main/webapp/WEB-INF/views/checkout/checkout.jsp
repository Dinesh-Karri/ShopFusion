<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Checkout | ShopFusion — Premium Fashion</title>

    <!-- Header CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">

    <!-- Checkout CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/checkout.css">

    <!-- Hosted Official Razorpay Checkout Script (Official CDN) -->
    <script src="https://checkout.razorpay.com/v1/checkout.js"></script>

    <!-- CSRF Token for Secure POST Requests -->
    <meta name="csrf-token" content="<%= com.shopfusion.util.CsrfUtil.getOrCreateToken(request.getSession()) %>">
</head>
<body>

<!-- Header -->
<jsp:include page="../common/header.jsp"/>

<main class="sf-checkout-page">
    <div class="sf-checkout-container">

        <!-- Flash Messages -->
        <c:if test="${not empty errorMessage}">
            <div style="background: #fef2f2; border: 1px solid #fecaca; color: #dc2626; padding: 14px 18px; border-radius: 8px; font-size: 14px; font-weight: 500; margin-bottom: 24px; display: flex; align-items: center; gap: 10px;" role="alert">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <circle cx="12" cy="12" r="10"/>
                    <line x1="12" y1="8" x2="12" y2="12"/>
                    <line x1="12" y1="16" x2="12.01" y2="16"/>
                </svg>
                <span><c:out value="${errorMessage}"/></span>
            </div>
        </c:if>

        <c:if test="${not empty successMessage}">
            <div style="background: #ecfdf5; border: 1px solid #a7f3d0; color: #059669; padding: 14px 18px; border-radius: 8px; font-size: 14px; font-weight: 500; margin-bottom: 24px; display: flex; align-items: center; gap: 10px;" role="alert">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                    <polyline points="22 4 12 14.01 9 11.01"/>
                </svg>
                <span><c:out value="${successMessage}"/></span>
            </div>
        </c:if>

        <c:choose>
            <%-- =========================================================
                 EMPTY STATE (No active cart AND no existing order to pay)
                 ========================================================= --%>
            <c:when test="${empty order and (empty cart or empty cart.items)}">
                <div style="background: #ffffff; border: 1px solid #e2e8f0; border-radius: 12px; padding: 60px 24px; text-align: center; max-width: 540px; margin: 40px auto; box-shadow: 0 4px 20px -2px rgba(0, 0, 0, 0.05);">
                    <div style="width: 64px; height: 64px; border-radius: 50%; background: #f1f5f9; display: flex; align-items: center; justify-content: center; margin: 0 auto 20px; color: #64748b;">
                        <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M4 5h2l2 11h10l2-8H7"/>
                            <circle cx="10" cy="20" r="1.5"/>
                            <circle cx="18" cy="20" r="1.5"/>
                        </svg>
                    </div>
                    <h1 style="font-size: 22px; font-weight: 700; color: #0f172a; margin: 0 0 10px;">Your bag is empty</h1>
                    <p style="font-size: 14px; color: #64748b; margin: 0 0 24px; line-height: 1.5;">You cannot proceed to checkout without any items in your shopping bag. Explore our catalog and select your favorite pieces.</p>
                    <a href="${pageContext.request.contextPath}/products" style="display: inline-flex; align-items: center; gap: 8px; background: #111827; color: #ffffff; text-decoration: none; padding: 12px 24px; border-radius: 8px; font-size: 14px; font-weight: 600;">
                        <span>Browse Catalog</span>
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                            <line x1="5" y1="12" x2="19" y2="12"/>
                            <polyline points="12 5 19 12 12 19"/>
                        </svg>
                    </a>
                </div>
            </c:when>

            <%-- =========================================================
                 ACTIVE CHECKOUT / PAYMENT RETRY
                 ========================================================= --%>
            <c:otherwise>
                <div class="sf-checkout-header">
                    <h1 class="sf-checkout-title">
                        <c:choose>
                            <c:when test="${not empty order}">Complete Payment</c:when>
                            <c:otherwise>Checkout</c:otherwise>
                        </c:choose>
                    </h1>
                    <p class="sf-checkout-subtitle">
                        <c:choose>
                            <c:when test="${not empty order}">Pay securely for Order <strong><c:out value="${order.orderNumber}"/></strong> with Razorpay.</c:when>
                            <c:otherwise>Complete your shipping address and pay securely with Razorpay.</c:otherwise>
                        </c:choose>
                    </p>
                </div>

                <form id="checkoutForm" action="${pageContext.request.contextPath}/checkout/place-order" method="post">
                    <div class="sf-checkout-grid">

                        <!-- Left Column: Checkout Steps -->
                        <div class="sf-checkout-sections">

                            <!-- Step 1: Shipping Address -->
                            <div class="sf-checkout-card">
                                <div class="sf-card-header">
                                    <div class="sf-step-num">1</div>
                                    <h2 class="sf-card-title">Shipping Address</h2>
                                </div>

                                <c:choose>
                                    <%-- If paying for an already-placed order, display its immutable shipping address --%>
                                    <c:when test="${not empty order and not empty order.shippingAddress}">
                                        <div class="sf-address-card" style="border-color: var(--co-primary); background-color: #fafbfc;">
                                            <div class="sf-address-card-top">
                                                <span class="sf-addr-type-pill"><c:out value="${order.shippingAddress.addressType}"/></span>
                                                <span class="sf-addr-type-pill sf-addr-default-pill">Confirmed Delivery Address</span>
                                            </div>
                                            <div class="sf-addr-name"><c:out value="${order.shippingAddress.fullName}"/></div>
                                            <div class="sf-addr-line"><c:out value="${order.shippingAddress.formattedAddress}"/></div>
                                            <div class="sf-addr-phone">Phone: <strong><c:out value="${order.shippingAddress.phone}"/></strong></div>
                                        </div>
                                    </c:when>

                                    <%-- Otherwise, customer has saved addresses to select from --%>
                                    <c:when test="${not empty addresses}">
                                        <div class="sf-address-list">
                                            <c:forEach items="${addresses}" var="addr" varStatus="status">
                                                <label class="sf-address-card-label">
                                                    <input type="radio"
                                                           name="addressId"
                                                           value="${addr.id}"
                                                           ${(addr.defaultAddress or (status.first and not addr.defaultAddress)) ? 'checked' : ''}
                                                           onchange="toggleNewAddressSection(false)">
                                                    <div class="sf-address-card">
                                                        <div class="sf-address-card-top">
                                                            <span class="sf-addr-type-pill"><c:out value="${addr.addressType}"/></span>
                                                            <c:if test="${addr.defaultAddress}">
                                                                <span class="sf-addr-type-pill sf-addr-default-pill">Default</span>
                                                            </c:if>
                                                        </div>
                                                        <div class="sf-addr-name"><c:out value="${addr.fullName}"/></div>
                                                        <div class="sf-addr-line"><c:out value="${addr.formattedAddress}"/></div>
                                                        <div class="sf-addr-phone">Phone: <c:out value="${addr.phone}"/></div>
                                                    </div>
                                                </label>
                                            </c:forEach>

                                            <!-- Option to select new address -->
                                            <label class="sf-address-card-label">
                                                <input type="radio"
                                                       name="addressId"
                                                       value="new"
                                                       id="radioNewAddress"
                                                       onchange="toggleNewAddressSection(true)">
                                                <div class="sf-address-card" style="display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; border-style: dashed; min-height: 140px;">
                                                    <div style="width: 36px; height: 36px; border-radius: 50%; background: #f1f5f9; display: flex; align-items: center; justify-content: center; margin-bottom: 8px; color: #111827;">
                                                        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                            <line x1="12" y1="5" x2="12" y2="19"/>
                                                            <line x1="5" y1="12" x2="19" y2="12"/>
                                                        </svg>
                                                    </div>
                                                    <div class="sf-addr-name" style="font-size: 14px;">Add New Address</div>
                                                    <div class="sf-addr-line" style="font-size: 12px;">Deliver to a different location</div>
                                                </div>
                                            </label>
                                        </div>

                                        <!-- New Address Form Fields (Hidden by default when saved address selected) -->
                                        <div id="newAddressSection" style="display: none; border-top: 1px solid #e2e8f0; padding-top: 20px; margin-top: 10px;">
                                            <h3 style="font-size: 15px; font-weight: 700; margin: 0 0 16px 0; color: #0f172a;">New Delivery Address Details</h3>
                                            <div class="sf-form-row">
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="fullName">Full Name *</label>
                                                    <input type="text" id="fullName" name="fullName" class="sf-input" placeholder="e.g. Dinesh Kumar">
                                                </div>
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="phone">Phone Number *</label>
                                                    <input type="tel" id="phone" name="phone" class="sf-input" placeholder="10-digit mobile number">
                                                </div>
                                            </div>

                                            <div class="sf-form-group">
                                                <label class="sf-form-label" for="addressLine1">Street Address / Flat / Building *</label>
                                                <input type="text" id="addressLine1" name="addressLine1" class="sf-input" placeholder="House/Flat number, Road, Area">
                                            </div>

                                            <div class="sf-form-group">
                                                <label class="sf-form-label" for="addressLine2">Landmark / Suite (Optional)</label>
                                                <input type="text" id="addressLine2" name="addressLine2" class="sf-input" placeholder="Near metro station, landmark">
                                            </div>

                                            <div class="sf-form-row">
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="city">City *</label>
                                                    <input type="text" id="city" name="city" class="sf-input" placeholder="City / Town">
                                                </div>
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="state">State *</label>
                                                    <input type="text" id="state" name="state" class="sf-input" placeholder="State">
                                                </div>
                                            </div>

                                            <div class="sf-form-row">
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="pincode">PIN Code *</label>
                                                    <input type="text" id="pincode" name="pincode" class="sf-input" placeholder="6-digit postal code">
                                                </div>
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="addressType">Address Type</label>
                                                    <select id="addressType" name="addressType" class="sf-select">
                                                        <option value="HOME">Home</option>
                                                        <option value="WORK">Work / Office</option>
                                                        <option value="OTHER">Other</option>
                                                    </select>
                                                </div>
                                            </div>

                                            <div style="display: flex; align-items: center; gap: 8px; margin-top: 6px;">
                                                <input type="checkbox" id="isDefault" name="isDefault" value="true" style="width: 16px; height: 16px; cursor: pointer;">
                                                <label for="isDefault" style="font-size: 13px; color: #475569; cursor: pointer;">Save as default shipping address</label>
                                            </div>
                                        </div>
                                    </c:when>

                                    <%-- Customer has NO saved addresses --%>
                                    <c:otherwise>
                                        <input type="hidden" name="addressId" value="new">
                                        <div id="newAddressSection">
                                            <p style="font-size: 13.5px; color: #64748b; margin: 0 0 16px 0;">Please enter your delivery address details below.</p>
                                            <div class="sf-form-row">
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="fullName">Full Name *</label>
                                                    <input type="text" id="fullName" name="fullName" class="sf-input" placeholder="e.g. Dinesh Kumar" required>
                                                </div>
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="phone">Phone Number *</label>
                                                    <input type="tel" id="phone" name="phone" class="sf-input" placeholder="10-digit mobile number" required>
                                                </div>
                                            </div>

                                            <div class="sf-form-group">
                                                <label class="sf-form-label" for="addressLine1">Street Address / Flat / Building *</label>
                                                <input type="text" id="addressLine1" name="addressLine1" class="sf-input" placeholder="House/Flat number, Road, Area" required>
                                            </div>

                                            <div class="sf-form-group">
                                                <label class="sf-form-label" for="addressLine2">Landmark / Suite (Optional)</label>
                                                <input type="text" id="addressLine2" name="addressLine2" class="sf-input" placeholder="Near landmark, building number">
                                            </div>

                                            <div class="sf-form-row">
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="city">City *</label>
                                                    <input type="text" id="city" name="city" class="sf-input" placeholder="City / Town" required>
                                                </div>
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="state">State *</label>
                                                    <input type="text" id="state" name="state" class="sf-input" placeholder="State" required>
                                                </div>
                                            </div>

                                            <div class="sf-form-row">
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="pincode">PIN Code *</label>
                                                    <input type="text" id="pincode" name="pincode" class="sf-input" placeholder="6-digit postal code" required>
                                                </div>
                                                <div class="sf-form-group">
                                                    <label class="sf-form-label" for="addressType">Address Type</label>
                                                    <select id="addressType" name="addressType" class="sf-select">
                                                        <option value="HOME">Home</option>
                                                        <option value="WORK">Work / Office</option>
                                                        <option value="OTHER">Other</option>
                                                    </select>
                                                </div>
                                            </div>

                                            <div style="display: flex; align-items: center; gap: 8px; margin-top: 6px;">
                                                <input type="checkbox" id="isDefault" name="isDefault" value="true" checked style="width: 16px; height: 16px; cursor: pointer;">
                                                <label for="isDefault" style="font-size: 13px; color: #475569; cursor: pointer;">Save as default shipping address</label>
                                            </div>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <!-- Step 2: Payment Method (Razorpay) -->
                            <div class="sf-checkout-card">
                                <div class="sf-card-header">
                                    <div class="sf-step-num">2</div>
                                    <h2 class="sf-card-title">Payment Method</h2>
                                </div>
                                <div class="sf-payment-card-content sf-payment-selected">
                                    <div class="sf-payment-method-row">
                                        <div class="sf-payment-icon-wrap">
                                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                                <rect x="2" y="5" width="20" height="14" rx="2"/>
                                                <line x1="2" y1="10" x2="22" y2="10"/>
                                            </svg>
                                        </div>
                                        <div style="flex: 1;">
                                            <div style="display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 8px;">
                                                <span class="sf-payment-method-name">Online Payment — Razorpay</span>
                                                <span class="sf-payment-badge">Cards &bull; UPI &bull; NetBanking &bull; Wallets</span>
                                            </div>
                                        </div>
                                    </div>
                                    <p class="sf-payment-desc">
                                        Complete your order securely through Razorpay gateway. Supports UPI (Google Pay, PhonePe, Paytm), Credit &amp; Debit Cards (Visa, Mastercard, RuPay), and major NetBanking portals.
                                    </p>
                                    <div class="sf-payment-trust-bar">
                                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                                            <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                                            <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                                        </svg>
                                        <span>256-bit Encrypted Checkout</span>
                                        &bull;
                                        <span>PCI-DSS Compliant Gateway</span>
                                    </div>
                                </div>
                            </div>

                            <!-- Step 3: Review Items -->
                            <div class="sf-checkout-card">
                                <div class="sf-card-header">
                                    <div class="sf-step-num">3</div>
                                    <h2 class="sf-card-title">Review Items (<c:out value="${not empty order ? order.totalQuantity : cart.totalQuantity}"/>)</h2>
                                </div>
                                <div class="sf-review-items">
                                    <c:choose>
                                        <%-- Render items from order if available --%>
                                        <c:when test="${not empty order}">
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
                                                            Qty: <strong>${item.quantity}</strong>
                                                        </div>
                                                    </div>
                                                    <div class="sf-review-total">
                                                        &#8377;<c:out value="${item.formattedTotalPrice}"/>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </c:when>

                                        <%-- Otherwise render items from active cart --%>
                                        <c:otherwise>
                                            <c:forEach items="${cart.items}" var="item">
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
                                                            Qty: <strong>${item.quantity}</strong>
                                                        </div>
                                                    </div>
                                                    <div class="sf-review-total">
                                                        &#8377;<c:out value="${item.formattedLineTotal}"/>
                                                    </div>
                                                </div>
                                            </c:forEach>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>

                        </div>

                        <!-- Right Column: Order Summary & Razorpay CTA -->
                        <div class="sf-checkout-summary-column">
                            <div class="sf-checkout-summary-card">
                                <h2 class="sf-summary-title">Order Summary</h2>

                                <c:if test="${not empty order}">
                                    <div style="background: #f1f5f9; padding: 8px 12px; border-radius: 6px; font-size: 12.5px; margin-bottom: 14px; display: flex; justify-content: space-between; align-items: center;">
                                        <span style="color: #64748b;">Order Reference:</span>
                                        <strong style="color: #0f172a;"><c:out value="${order.orderNumber}"/></strong>
                                    </div>
                                </c:if>

                                <div class="sf-summary-rows">
                                    <div class="sf-summary-row">
                                        <span>Items Subtotal (<c:out value="${not empty order ? order.totalQuantity : cart.totalQuantity}"/>)</span>
                                        <span class="val">&#8377;<c:out value="${not empty order ? order.formattedSubtotal : cart.formattedSubtotal}"/></span>
                                    </div>
                                    <div class="sf-summary-row">
                                        <span>Standard Delivery</span>
                                        <span class="val" style="color: #10b981; font-weight: 600;">FREE</span>
                                    </div>
                                    <div class="sf-summary-row">
                                        <span>Estimated Taxes</span>
                                        <span class="val">&#8377;0</span>
                                    </div>
                                    <div class="sf-summary-divider"></div>
                                    <div class="sf-summary-total-row">
                                        <span>Total Amount</span>
                                        <span class="sf-summary-grand-total">&#8377;<c:out value="${not empty order ? order.formattedTotalAmount : cart.formattedSubtotal}"/></span>
                                    </div>
                                </div>

                                <!-- Payment Dynamic Alert Box -->
                                <div id="paymentAlert" class="sf-payment-alert" style="display: none;" role="alert">
                                    <div class="sf-alert-icon">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                            <circle cx="12" cy="12" r="10"/>
                                            <line x1="12" y1="8" x2="12" y2="12"/>
                                            <line x1="12" y1="16" x2="12.01" y2="16"/>
                                        </svg>
                                    </div>
                                    <div id="paymentAlertMessage" class="sf-alert-text"></div>
                                </div>

                                <!-- Payment CTA Button -->
                                <button type="button" id="btnPlaceOrder" class="sf-btn-place-order" onclick="initiatePayment()">
                                    <svg id="btnPlaceOrderIcon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                        <rect x="2" y="5" width="20" height="14" rx="2"/>
                                        <line x1="2" y1="10" x2="22" y2="10"/>
                                    </svg>
                                    <span id="btnPlaceOrderText">Pay Securely with Razorpay</span>
                                </button>

                                <div style="margin-top: 24px; display: flex; flex-direction: column; gap: 10px; font-size: 12px; color: #64748b;">
                                    <div style="display: flex; align-items: center; gap: 8px;">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                            <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                                        </svg>
                                        <span>Secure 256-Bit SSL Checkout</span>
                                    </div>
                                    <div style="display: flex; align-items: center; gap: 8px;">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                            <circle cx="12" cy="12" r="10"/>
                                            <path d="m9 12 2 2 4-4"/>
                                        </svg>
                                        <span>100% Genuine Designer Fashion</span>
                                    </div>
                                    <div style="display: flex; align-items: center; gap: 8px;">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                            <polyline points="23 4 23 10 17 10"/>
                                            <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
                                        </svg>
                                        <span>30-Day Hassle-Free Returns</span>
                                    </div>
                                </div>
                            </div>
                        </div>

                    </div>
                </form>
            </c:otherwise>
        </c:choose>

    </div>
</main>

<script>
    // Context & State Configuration
    const contextPath = '${pageContext.request.contextPath}';
    let currentOrderId = ${not empty order ? order.id : 'null'};
    let isProcessing = false;

    // Prefill data safely extracted from authenticated session user
    const userPrefill = {
        name: '<c:out value="${sessionScope.loggedInUser.name}"/>',
        email: '<c:out value="${sessionScope.loggedInUser.email}"/>',
        phone: '<c:out value="${sessionScope.loggedInUser.phone}"/>'
    };

    /**
     * Retrieves the CSRF token from the meta tag for secure AJAX requests.
     */
    function getCsrfToken() {
        var meta = document.querySelector('meta[name="csrf-token"]');
        return meta ? meta.getAttribute('content') : '';
    }

    function toggleNewAddressSection(show) {
        var section = document.getElementById('newAddressSection');
        if (!section) return;

        section.style.display = show ? 'block' : 'none';

        var requiredInputs = section.querySelectorAll('input:not([type="checkbox"]):not(#addressLine2)');
        requiredInputs.forEach(function(input) {
            if (show) {
                input.setAttribute('required', 'required');
            } else {
                input.removeAttribute('required');
            }
        });
    }

    function showPaymentAlert(message, isWarning) {
        var alertBox = document.getElementById('paymentAlert');
        var alertMsg = document.getElementById('paymentAlertMessage');
        if (!alertBox || !alertMsg) return;

        alertMsg.textContent = message;
        alertBox.className = 'sf-payment-alert' + (isWarning ? ' sf-alert-warning' : '');
        alertBox.style.display = 'flex';
        alertBox.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
    }

    function hidePaymentAlert() {
        var alertBox = document.getElementById('paymentAlert');
        if (alertBox) {
            alertBox.style.display = 'none';
        }
    }

    function setButtonLoading(loading, message) {
        var btn = document.getElementById('btnPlaceOrder');
        var btnText = document.getElementById('btnPlaceOrderText');
        var btnIcon = document.getElementById('btnPlaceOrderIcon');
        if (!btn || !btnText) return;

        isProcessing = loading;
        btn.disabled = loading;

        if (loading) {
            btnText.textContent = message || 'Processing Payment...';
            if (btnIcon) {
                btnIcon.outerHTML = '<svg id="btnPlaceOrderIcon" class="sf-spinner" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M21 12a9 9 0 1 1-6.219-8.56"/></svg>';
            }
        } else {
            btnText.textContent = message || 'Pay Securely with Razorpay';
            var existingSpinner = document.getElementById('btnPlaceOrderIcon');
            if (existingSpinner) {
                existingSpinner.outerHTML = '<svg id="btnPlaceOrderIcon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><rect x="2" y="5" width="20" height="14" rx="2"/><line x1="2" y1="10" x2="22" y2="10"/></svg>';
            }
        }
    }

    /**
     * Primary Payment Entrypoint
     */
    async function initiatePayment() {
        if (isProcessing) return;
        hidePaymentAlert();

        // STEP A: Ensure local order exists
        if (!currentOrderId) {
            var form = document.getElementById('checkoutForm');
            if (form && !form.checkValidity()) {
                form.reportValidity();
                return;
            }

            setButtonLoading(true, 'Preparing Order...');

            try {
                var formData = new FormData(form);
                var orderResponse = await fetch(contextPath + '/checkout/place-order', {
                    method: 'POST',
                    headers: {
                        'X-Requested-With': 'XMLHttpRequest',
                        'Accept': 'application/json',
                        'X-CSRF-Token': getCsrfToken()
                    },
                    body: new URLSearchParams(formData)
                });

                var orderData = await orderResponse.json();
                if (!orderResponse.ok || !orderData.success) {
                    setButtonLoading(false, 'Pay Securely with Razorpay');
                    showPaymentAlert(orderData.message || 'Unable to place order. Please review your shipping details.');
                    return;
                }

                currentOrderId = orderData.orderId;
            } catch (err) {
                setButtonLoading(false, 'Pay Securely with Razorpay');
                showPaymentAlert('Unable to connect to checkout service. Please check your connection and try again.');
                return;
            }
        }

        // STEP B: Create Razorpay Gateway Order
        setButtonLoading(true, 'Preparing Payment...');

        let createOrderData;
        try {
            var params = new URLSearchParams();
            params.append('orderId', currentOrderId);

            var createResp = await fetch(contextPath + '/payment/create-order', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8',
                    'X-CSRF-Token': getCsrfToken()
                },
                body: params.toString()
            });

            createOrderData = await createResp.json();

            if (!createResp.ok || !createOrderData.success) {
                setButtonLoading(false, 'Retry Payment with Razorpay');
                showPaymentAlert(createOrderData.message || 'Payment gateway order creation failed. Your order is preserved and ready for retry.', true);
                return;
            }
        } catch (netErr) {
            setButtonLoading(false, 'Retry Payment with Razorpay');
            showPaymentAlert('Unable to communicate with the payment server. Please click Retry to try again.');
            return;
        }

        // Validate backend response parameters
        if (!createOrderData.keyId || !createOrderData.razorpayOrderId || !createOrderData.amount) {
            setButtonLoading(false, 'Retry Payment with Razorpay');
            showPaymentAlert('Incomplete payment parameters received from server. Please retry.');
            return;
        }

        // Verify Razorpay Checkout SDK is available
        if (typeof Razorpay === 'undefined') {
            setButtonLoading(false, 'Retry Payment with Razorpay');
            showPaymentAlert('Razorpay Checkout failed to load. Please check your network connection and retry.');
            return;
        }

        // STEP C: Initialize Hosted Razorpay Checkout
        var options = {
            key: createOrderData.keyId,
            amount: createOrderData.amount,
            currency: createOrderData.currency || 'INR',
            name: 'ShopFusion',
            description: 'Fashion Order Payment (' + (createOrderData.orderNumber || '') + ')',
            order_id: createOrderData.razorpayOrderId,
            handler: function(response) {
                // Authoritative callback upon customer authorization
                handlePaymentSuccess(response, currentOrderId, createOrderData.orderNumber);
            },
            modal: {
                ondismiss: function() {
                    setButtonLoading(false, 'Retry Payment with Razorpay');
                    showPaymentAlert('Payment window was closed. Your order is preserved and available for payment retry.', true);
                }
            },
            theme: {
                color: '#111827'
            }
        };

        // Add prefill details if available
        var prefill = {};
        if (userPrefill.name) prefill.name = userPrefill.name;
        if (userPrefill.email) prefill.email = userPrefill.email;
        if (userPrefill.phone) prefill.contact = userPrefill.phone;
        if (Object.keys(prefill).length > 0) {
            options.prefill = prefill;
        }

        setButtonLoading(true, 'Processing Payment...');

        try {
            var rzp = new Razorpay(options);
            rzp.on('payment.failed', function(failureResp) {
                setButtonLoading(false, 'Retry Payment with Razorpay');
                var desc = (failureResp && failureResp.error && failureResp.error.description)
                        ? failureResp.error.description
                        : 'Payment could not be completed. Your order is still available for payment retry.';
                showPaymentAlert(desc);
            });
            rzp.open();
        } catch (rzpErr) {
            setButtonLoading(false, 'Retry Payment with Razorpay');
            showPaymentAlert('Unable to initialize payment dialog. Please click Retry.');
        }
    }

    /**
     * Authoritative Server-Side Verification Callback
     */
    async function handlePaymentSuccess(rzpResponse, orderId, orderNumberFallback) {
        if (!rzpResponse || !rzpResponse.razorpay_payment_id || !rzpResponse.razorpay_order_id || !rzpResponse.razorpay_signature) {
            setButtonLoading(false, 'Retry Payment with Razorpay');
            showPaymentAlert('Incomplete payment response received from gateway. Verification aborted.');
            return;
        }

        setButtonLoading(true, 'Verifying Payment with Server...');

        try {
            var verifyParams = new URLSearchParams();
            verifyParams.append('orderId', orderId);
            verifyParams.append('razorpay_order_id', rzpResponse.razorpay_order_id);
            verifyParams.append('razorpay_payment_id', rzpResponse.razorpay_payment_id);
            verifyParams.append('razorpay_signature', rzpResponse.razorpay_signature);
            verifyParams.append('paymentMethod', 'online');

            var verifyResp = await fetch(contextPath + '/payment/verify', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded; charset=UTF-8',
                    'X-CSRF-Token': getCsrfToken()
                },
                body: verifyParams.toString()
            });

            var verifyData = await verifyResp.json();

            if (verifyResp.ok && verifyData.success) {
                // Cryptographic validation succeeded on backend!
                var targetOrderNumber = verifyData.orderNumber || orderNumberFallback;
                window.location.href = contextPath + '/order/success?orderNumber=' + encodeURIComponent(targetOrderNumber);
            } else {
                setButtonLoading(false, 'Retry Payment with Razorpay');
                showPaymentAlert(verifyData.message || 'Payment verification failed. Your order status remains unchanged.');
            }
        } catch (netErr) {
            setButtonLoading(false, 'Retry Payment with Razorpay');
            showPaymentAlert('Network error during verification. Your payment may have been processed; please check your order status before retrying.');
        }
    }
</script>

</body>
</html>
