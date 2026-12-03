<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>Inventory Management — ShopFusion Admin</title>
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
                <span class="bc-current">Inventory</span>
            </nav>
            <h1 class="admin-page-title">Inventory & Stock Tracking</h1>
            <p class="admin-page-subtitle">Inspect SKU inventory levels, reserved stock, reorder thresholds, and adjust inventory movements.</p>
        </div>
        <div>
            <span class="pending-count-badge">${inventory.size()} SKUs</span>
        </div>
    </div>

    <jsp:include page="admin-nav.jsp">
        <jsp:param name="activeTab" value="inventory"/>
    </jsp:include>

    <div id="adminAlertBox" class="admin-alert" style="display: none;"></div>

    <div class="admin-table-card">
        <table class="admin-data-table">
            <thead>
                <tr>
                    <th>Variant ID</th>
                    <th>Product Name</th>
                    <th>SKU</th>
                    <th>Size</th>
                    <th>Color</th>
                    <th>Available Stock</th>
                    <th>Reserved Stock</th>
                    <th>Reorder Level</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${inventory}">
                    <tr>
                        <td><strong>${item.variantId}</strong></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/product?id=${item.productId}" target="_blank" style="color: #0f172a; font-weight: 600; text-decoration: none;">
                                ${item.productName}
                            </a>
                        </td>
                        <td><code>${item.sku}</code></td>
                        <td>${item.size}</td>
                        <td>${item.color}</td>
                        <td>
                            <span style="font-weight: 700; ${item.availableQuantity <= item.reorderLevel ? 'color: #dc2626;' : 'color: #16a34a;'}">
                                ${item.availableQuantity}
                            </span>
                            <c:if test="${item.availableQuantity <= item.reorderLevel}">
                                <span style="font-size: 10px; background: #fee2e2; color: #991b1b; padding: 2px 5px; border-radius: 4px; margin-left: 4px;">Low</span>
                            </c:if>
                        </td>
                        <td style="color: #64748b;">${item.reservedQuantity}</td>
                        <td style="color: #64748b;">${item.reorderLevel}</td>
                        <td>
                            <button type="button" class="btn-action btn-inspect"
                                    onclick="openAdjustStockModal(${item.variantId}, ${item.availableQuantity}, '${item.sku}')">
                                Adjust Stock
                            </button>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>

    <!-- Adjust Stock Modal -->
    <div id="adjustStockModal" class="admin-modal" style="display: none;">
        <div class="modal-backdrop" onclick="closeAdjustStockModal()"></div>
        <div class="modal-dialog" style="max-width: 480px;">
            <div class="modal-header">
                <h3>Adjust Stock Level</h3>
                <button type="button" class="modal-close-btn" onclick="closeAdjustStockModal()">&times;</button>
            </div>
            <form id="adjustStockForm" onsubmit="submitStockAdjustment(event)" style="padding: 20px; display: flex; flex-direction: column; gap: 14px;">
                <input type="hidden" id="adjustVariantId" name="variantId">
                <div>
                    <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">SKU</label>
                    <input type="text" id="adjustSku" readonly style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px; background: #f8fafc; color: #475569; font-family: monospace;">
                </div>
                <div>
                    <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">New Stock Quantity *</label>
                    <input type="number" id="adjustNewQty" name="newQuantity" min="0" required style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;">
                </div>
                <div>
                    <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Adjustment Reason / Notes</label>
                    <input type="text" id="adjustNotes" name="notes" placeholder="e.g. Restocked batch or physical count audit" value="Admin inventory adjustment" style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;">
                </div>
                <div style="display: flex; justify-content: flex-end; gap: 10px; margin-top: 10px;">
                    <button type="button" class="btn-action" style="background: #e2e8f0; color: #334155; padding: 9px 18px;" onclick="closeAdjustStockModal()">Cancel</button>
                    <button type="submit" class="btn-primary-action" id="adjustStockSubmitBtn">Save Adjustment</button>
                </div>
            </form>
        </div>
    </div>
</main>

<script>
    const csrfToken = document.querySelector('meta[name="csrf-token"]')?.getAttribute("content") || "";
    const contextPath = "${pageContext.request.contextPath}";
    let currentStockQuantity = 0;

    function openAdjustStockModal(variantId, currentQty, sku) {
        currentStockQuantity = currentQty;
        document.getElementById("adjustVariantId").value = variantId;
        document.getElementById("adjustSku").value = sku;
        document.getElementById("adjustNewQty").value = currentQty;
        document.getElementById("adjustStockModal").style.display = "block";
    }

    function closeAdjustStockModal() {
        document.getElementById("adjustStockModal").style.display = "none";
    }

    async function submitStockAdjustment(e) {
        e.preventDefault();
        const variantId = document.getElementById("adjustVariantId").value;
        const newQty = parseInt(document.getElementById("adjustNewQty").value, 10);
        const notes = document.getElementById("adjustNotes").value;
        const submitBtn = document.getElementById("adjustStockSubmitBtn");
        submitBtn.disabled = true;
        submitBtn.textContent = "Saving...";

        try {
            const body = new URLSearchParams({
                variantId: variantId,
                newQuantity: newQty,
                movementType: newQty >= currentStockQuantity ? "RESTOCK" : "ADJUSTMENT",
                notes: notes || "Admin inventory adjustment",
                _csrf: csrfToken
            });

            const res = await fetch(contextPath + "/admin/inventory/adjust", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "X-CSRF-Token": csrfToken
                },
                body: body
            });
            const data = await res.json();
            if (data.success) {
                closeAdjustStockModal();
                showAlert(data.message, "success");
                setTimeout(() => window.location.reload(), 600);
            } else {
                showAlert(data.message || "Failed to adjust stock", "error");
                submitBtn.disabled = false;
                submitBtn.textContent = "Save Adjustment";
            }
        } catch (err) {
            showAlert("Network error during inventory adjustment", "error");
            submitBtn.disabled = false;
            submitBtn.textContent = "Save Adjustment";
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
