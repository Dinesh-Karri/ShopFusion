<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>Orders Management — ShopFusion Admin</title>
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
                <span class="bc-current">Orders</span>
            </nav>
            <h1 class="admin-page-title">Orders Management</h1>
            <p class="admin-page-subtitle">Inspect customer orders, track payments, and update lifecycle delivery states.</p>
        </div>
        <div>
            <span class="pending-count-badge">${orders.size()} Orders</span>
        </div>
    </div>

    <jsp:include page="admin-nav.jsp">
        <jsp:param name="activeTab" value="orders"/>
    </jsp:include>

    <div id="adminAlertBox" class="admin-alert" style="display: none;"></div>

    <div class="admin-table-card">
        <table class="admin-data-table">
            <thead>
                <tr>
                    <th>Order #</th>
                    <th>User ID</th>
                    <th>Total</th>
                    <th>Order Status</th>
                    <th>Payment Status</th>
                    <th>Date</th>
                    <th>Lifecycle Transition</th>
                    <th>Details</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="o" items="${orders}">
                    <tr id="order-row-${o.id}">
                        <td><strong>${o.orderNumber}</strong></td>
                        <td>User #${o.userId}</td>
                        <td>₹<fmt:formatNumber value="${o.totalAmount}" minFractionDigits="2"/></td>
                        <td>
                            <span class="status-badge-${o.orderStatus.toLowerCase()}" id="order-status-${o.id}">${o.orderStatus}</span>
                        </td>
                        <td>
                            <span class="status-badge-${o.paymentStatus.toLowerCase()}">${o.paymentStatus}</span>
                        </td>
                        <td style="font-size: 12px; color: #64748b;">${o.createdAt}</td>
                        <td>
                            <c:choose>
                                <c:when test="${o.orderStatus == 'PLACED'}">
                                    <div style="display: flex; gap: 4px;">
                                        <button class="btn-action btn-approve" onclick="updateOrderStatus(${o.id}, 'CONFIRMED')">Confirm</button>
                                        <button class="btn-action btn-reject" onclick="updateOrderStatus(${o.id}, 'CANCELLED')">Cancel</button>
                                    </div>
                                </c:when>
                                <c:when test="${o.orderStatus == 'CONFIRMED'}">
                                    <div style="display: flex; gap: 4px;">
                                        <button class="btn-action btn-approve" onclick="updateOrderStatus(${o.id}, 'PROCESSING')">Process</button>
                                        <button class="btn-action btn-reject" onclick="updateOrderStatus(${o.id}, 'CANCELLED')">Cancel</button>
                                    </div>
                                </c:when>
                                <c:when test="${o.orderStatus == 'PROCESSING'}">
                                    <div style="display: flex; gap: 4px;">
                                        <button class="btn-action btn-approve" onclick="updateOrderStatus(${o.id}, 'SHIPPED')">Ship</button>
                                        <button class="btn-action btn-reject" onclick="updateOrderStatus(${o.id}, 'CANCELLED')">Cancel</button>
                                    </div>
                                </c:when>
                                <c:when test="${o.orderStatus == 'SHIPPED'}">
                                    <button class="btn-action btn-approve" onclick="updateOrderStatus(${o.id}, 'DELIVERED')">Deliver</button>
                                </c:when>
                                <c:otherwise>
                                    <span style="font-size: 11px; color: #94a3b8; font-weight: 600;">Terminal</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <button type="button" class="btn-action btn-inspect" onclick="viewOrderItems(${o.id})">
                                Inspect
                            </button>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <!-- Modal for Order Details -->
    <div id="orderItemsModal" class="admin-modal" style="display: none;">
        <div class="modal-backdrop" onclick="closeOrderModal()"></div>
        <div class="modal-dialog" style="max-width: 720px;">
            <div class="modal-header">
                <h3 id="modalOrderNumber">Order Details</h3>
                <button type="button" class="modal-close-btn" onclick="closeOrderModal()">&times;</button>
            </div>
            <div class="modal-body" id="modalOrderBody">
                <div style="text-align:center; padding: 24px; color: #64748b;">Loading order details...</div>
            </div>
            <div class="modal-footer" style="padding: 14px 20px; border-top: 1px solid #e2e8f0; display: flex; justify-content: flex-end; background: #f8fafc;">
                <button type="button" class="btn-action" style="background: #e2e8f0; color: #334155;" onclick="closeOrderModal()">Close</button>
            </div>
        </div>
    </div>
</main>

<script>
    const csrfToken = document.querySelector('meta[name="csrf-token"]')?.getAttribute("content") || "";
    const contextPath = "${pageContext.request.contextPath}";

    async function updateOrderStatus(orderId, newStatus) {
        if (!confirm("Confirm transition order #" + orderId + " to " + newStatus + "?")) return;
        try {
            const res = await fetch(contextPath + "/admin/orders/status", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "X-CSRF-Token": csrfToken
                },
                body: new URLSearchParams({ orderId: orderId, status: newStatus, _csrf: csrfToken })
            });
            const data = await res.json();
            if (data.success) {
                showAlert(data.message, "success");
                setTimeout(() => window.location.reload(), 600);
            } else {
                showAlert(data.message || "Failed to update order status", "error");
            }
        } catch (err) {
            showAlert("Network error updating order status", "error");
        }
    }

    async function viewOrderItems(orderId) {
        const modal = document.getElementById("orderItemsModal");
        const body = document.getElementById("modalOrderBody");
        const title = document.getElementById("modalOrderNumber");
        modal.style.display = "block";
        body.innerHTML = "<div style='text-align:center; padding: 24px; color: #64748b;'>Loading order details...</div>";

        try {
            const res = await fetch(contextPath + "/admin/orders/details?id=" + orderId);
            const data = await res.json();
            if (data.success) {
                title.textContent = "Order #" + data.orderNumber + " Details";
                let html = "<div style='background: #fdf2f4; border: 1px solid #fbcfe8; border-radius: 8px; padding: 12px 16px; margin-bottom: 16px; display: flex; justify-content: space-between; align-items: center;'>";
                html += "<div><span style='font-size: 13px; color: #64748b;'>Status:</span> <span class='badge-status badge-" + (data.orderStatus ? data.orderStatus.toLowerCase() : "") + "'>" + data.orderStatus + "</span></div>";
                html += "<div><span style='font-size: 13px; color: #64748b;'>Grand Total:</span> <strong style='font-size: 16px; color: #c45f68;'>₹" + Number(data.totalAmount).toFixed(2) + "</strong></div>";
                html += "</div>";
                html += "<div style='overflow-x: auto;'><table class='admin-data-table' style='margin: 0;'><thead><tr><th>Item</th><th>SKU</th><th style='text-align:center;'>Qty</th><th style='text-align:right;'>Unit Price</th><th style='text-align:right;'>Total</th></tr></thead><tbody>";
                data.items.forEach(function (item) {
                    html += "<tr>";
                    html += "<td><strong>" + item.name + "</strong></td>";
                    html += "<td><code style='background: #f1f5f9; padding: 2px 6px; border-radius: 4px; font-size: 12px;'>" + item.sku + "</code></td>";
                    html += "<td style='text-align:center;'>" + item.quantity + "</td>";
                    html += "<td style='text-align:right;'>₹" + Number(item.unitPrice).toFixed(2) + "</td>";
                    html += "<td style='text-align:right; font-weight: 600; color: #0f172a;'>₹" + Number(item.totalPrice).toFixed(2) + "</td>";
                    html += "</tr>";
                });
                html += "</tbody></table></div>";
                body.innerHTML = html;
            } else {
                body.innerHTML = "<div style='color: #ef4444; padding: 16px;'>" + (data.message || "Unable to load order details.") + "</div>";
            }
        } catch (err) {
            body.innerHTML = "<div style='color: #ef4444; padding: 16px;'>Error fetching order details.</div>";
        }
    }

    function closeOrderModal() {
        document.getElementById("orderItemsModal").style.display = "none";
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
