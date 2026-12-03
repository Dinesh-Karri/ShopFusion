<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>Products Management — ShopFusion Admin</title>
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
                <span class="bc-current">Products</span>
            </nav>
            <h1 class="admin-page-title">Products Management</h1>
            <p class="admin-page-subtitle">Inspect catalog products, toggle active/inactive availability, and manage pricing.</p>
        </div>
        <div style="display: flex; gap: 12px; align-items: center;">
            <button type="button" class="btn-primary-action" onclick="openAddProductModal()">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" style="width: 16px; height: 16px;">
                    <line x1="12" y1="5" x2="12" y2="19"></line>
                    <line x1="5" y1="12" x2="19" y2="12"></line>
                </svg>
                <span>Add Product</span>
            </button>
            <span class="pending-count-badge">${products.size()} Products</span>
        </div>
    </div>

    <jsp:include page="admin-nav.jsp">
        <jsp:param name="activeTab" value="products"/>
    </jsp:include>

    <div id="adminAlertBox" class="admin-alert" style="display: none;"></div>

    <div class="admin-table-card">
        <table class="admin-data-table">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Image</th>
                    <th>Product Name</th>
                    <th>Brand</th>
                    <th>Category</th>
                    <th>Base Price</th>
                    <th>Discount Price</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${products}">
                    <tr id="product-row-${p.id}">
                        <td><strong>${p.id}</strong></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty p.imageUrl}">
                                    <img src="${pageContext.request.contextPath}${p.imageUrl}" alt="${p.name}" style="width: 44px; height: 44px; object-fit: contain; border-radius: 6px; border: 1px solid #e2e8f0;">
                                </c:when>
                                <c:otherwise>
                                    <div style="width: 44px; height: 44px; background: #f1f5f9; border-radius: 6px; display: flex; align-items: center; justify-content: center; font-size: 10px; color: #94a3b8;">No Img</div>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <a href="${pageContext.request.contextPath}/product?id=${p.id}" target="_blank" style="font-weight: 600; color: #0f172a; text-decoration: none;">
                                ${p.name}
                            </a>
                        </td>
                        <td>${p.brandName}</td>
                        <td>${p.categoryName}</td>
                        <td>₹<fmt:formatNumber value="${p.basePrice}" minFractionDigits="2"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty p.discountPrice}">
                                    ₹<fmt:formatNumber value="${p.discountPrice}" minFractionDigits="2"/>
                                </c:when>
                                <c:otherwise>
                                    <span style="color: #94a3b8;">&mdash;</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <span class="status-badge-${p.status.toLowerCase()}" id="status-badge-${p.id}">${p.status}</span>
                        </td>
                        <td>
                            <div style="display: flex; gap: 6px;">
                                <button type="button" class="btn-action ${p.status == 'ACTIVE' ? 'btn-reject' : 'btn-approve'}"
                                        onclick="toggleProductStatus(${p.id}, '${p.status == 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'}')">
                                    ${p.status == 'ACTIVE' ? 'Deactivate' : 'Activate'}
                                </button>
                                <button type="button" class="btn-action btn-inspect"
                                        onclick="openEditPriceModal(${p.id}, ${p.basePrice}, ${p.discountPrice != null ? p.discountPrice : 'null'})">
                                    Edit Price
                                </button>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</main>

<!-- Edit Price Modal -->
<div id="editPriceModal" class="admin-modal" style="display: none;">
    <div class="modal-backdrop" onclick="closeEditPriceModal()"></div>
    <div class="modal-dialog" style="max-width: 480px;">
        <div class="modal-header">
            <h3>Update Product Pricing</h3>
            <button type="button" class="modal-close-btn" onclick="closeEditPriceModal()">&times;</button>
        </div>
        <form id="editPriceForm" onsubmit="submitPriceUpdate(event)" style="padding: 20px; display: flex; flex-direction: column; gap: 14px;">
            <input type="hidden" id="editPriceProductId" name="productId">
            <div>
                <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Base Price (₹) *</label>
                <input type="number" step="0.01" min="0.01" id="editBasePrice" name="basePrice" required style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;">
            </div>
            <div>
                <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Discount Price (₹)</label>
                <input type="number" step="0.01" min="0.01" id="editDiscountPrice" name="discountPrice" placeholder="Optional" style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;">
            </div>
            <div style="display: flex; justify-content: flex-end; gap: 10px; margin-top: 10px;">
                <button type="button" class="btn-action" style="background: #e2e8f0; color: #334155; padding: 9px 18px;" onclick="closeEditPriceModal()">Cancel</button>
                <button type="submit" class="btn-primary-action" id="editPriceSubmitBtn">Update Price</button>
            </div>
        </form>
    </div>
</div>

<script>
    const csrfToken = document.querySelector('meta[name="csrf-token"]')?.getAttribute("content") || "";
    const contextPath = "${pageContext.request.contextPath}";

    async function toggleProductStatus(productId, newStatus) {
        if (!confirm("Are you sure you want to change status to " + newStatus + "?")) return;
        try {
            const res = await fetch(contextPath + "/admin/products/status", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "X-CSRF-Token": csrfToken
                },
                body: new URLSearchParams({ productId: productId, status: newStatus, _csrf: csrfToken })
            });
            const data = await res.json();
            if (data.success) {
                showAlert(data.message, "success");
                setTimeout(() => window.location.reload(), 600);
            } else {
                showAlert(data.message || "Failed to update product", "error");
            }
        } catch (err) {
            showAlert("Network error updating status", "error");
        }
    }

    function openEditPriceModal(productId, currentBase, currentDiscount) {
        document.getElementById("editPriceProductId").value = productId;
        document.getElementById("editBasePrice").value = currentBase;
        document.getElementById("editDiscountPrice").value = (currentDiscount && currentDiscount !== 'null') ? currentDiscount : '';
        document.getElementById("editPriceModal").style.display = "block";
    }

    function closeEditPriceModal() {
        document.getElementById("editPriceModal").style.display = "none";
    }

    async function submitPriceUpdate(e) {
        e.preventDefault();
        const productId = document.getElementById("editPriceProductId").value;
        const newBase = document.getElementById("editBasePrice").value;
        const newDiscount = document.getElementById("editDiscountPrice").value;
        const submitBtn = document.getElementById("editPriceSubmitBtn");
        submitBtn.disabled = true;
        submitBtn.textContent = "Updating...";

        try {
            const body = new URLSearchParams({
                productId: productId,
                basePrice: newBase,
                discountPrice: newDiscount || "",
                _csrf: csrfToken
            });
            const res = await fetch(contextPath + "/admin/products/price", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "X-CSRF-Token": csrfToken
                },
                body: body
            });
            const data = await res.json();
            if (data.success) {
                closeEditPriceModal();
                showAlert(data.message, "success");
                setTimeout(() => window.location.reload(), 600);
            } else {
                showAlert(data.message || "Failed to update price", "error");
                submitBtn.disabled = false;
                submitBtn.textContent = "Update Price";
            }
        } catch (err) {
            showAlert("Network error updating pricing", "error");
            submitBtn.disabled = false;
            submitBtn.textContent = "Update Price";
        }
    }

    function showAlert(msg, type) {
        const box = document.getElementById("adminAlertBox");
        box.textContent = msg;
        box.className = "admin-alert " + (type === "success" ? "alert-success" : "alert-error");
        box.style.display = "block";
        window.scrollTo({ top: 0, behavior: "smooth" });
    }

    function openAddProductModal() {
        document.getElementById("addProductModal").style.display = "block";
    }

    function closeAddProductModal() {
        document.getElementById("addProductModal").style.display = "none";
        document.getElementById("addProductForm").reset();
    }

    async function submitAddProduct(e) {
        e.preventDefault();
        const form = document.getElementById("addProductForm");
        const formData = new FormData(form);
        const params = new URLSearchParams();
        for (const [key, value] of formData.entries()) {
            params.append(key, value);
        }
        params.append("_csrf", csrfToken);

        try {
            const res = await fetch(contextPath + "/admin/products/create", {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded",
                    "X-CSRF-Token": csrfToken
                },
                body: params
            });
            const data = await res.json();
            if (data.success) {
                closeAddProductModal();
                showAlert(data.message, "success");
                setTimeout(() => window.location.reload(), 600);
            } else {
                alert(data.message || "Failed to add product");
            }
        } catch (err) {
            alert("Network error creating product");
        }
    }
</script>

<!-- Add Product Modal -->
<div id="addProductModal" class="admin-modal" style="display: none;">
    <div class="modal-backdrop" onclick="closeAddProductModal()"></div>
    <div class="modal-dialog" style="max-width: 580px;">
        <div class="modal-header">
            <h3>Add New Product</h3>
            <button type="button" class="modal-close-btn" onclick="closeAddProductModal()">&times;</button>
        </div>
        <form id="addProductForm" onsubmit="submitAddProduct(event)" style="padding: 20px; display: flex; flex-direction: column; gap: 14px;">
            <div>
                <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Product Name *</label>
                <input type="text" name="name" required style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;" placeholder="e.g. Premium Silk Blend Blazer">
            </div>
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                <div>
                    <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Base Price (₹) *</label>
                    <input type="number" step="0.01" min="0.01" name="basePrice" required style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;" placeholder="1999.00">
                </div>
                <div>
                    <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Discount Price (₹)</label>
                    <input type="number" step="0.01" min="0.01" name="discountPrice" style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;" placeholder="1499.00">
                </div>
            </div>
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 12px;">
                <div>
                    <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Category ID</label>
                    <input type="number" name="categoryId" value="1" style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;" placeholder="1">
                </div>
                <div>
                    <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Brand ID</label>
                    <input type="number" name="brandId" value="1" style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;" placeholder="1">
                </div>
            </div>
            <div>
                <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Image URL</label>
                <input type="text" name="imageUrl" style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;" placeholder="/images/products/sample.jpg">
            </div>
            <div>
                <label style="display: block; font-size: 13px; font-weight: 600; color: #334155; margin-bottom: 4px;">Gender</label>
                <select name="gender" style="width: 100%; height: 38px; border: 1px solid #cbd5e1; border-radius: 6px; padding: 0 12px; font-size: 14px;">
                    <option value="MEN">Men</option>
                    <option value="WOMEN">Women</option>
                    <option value="KIDS">Kids</option>
                    <option value="UNISEX" selected>Unisex</option>
                </select>
            </div>
            <div style="display: flex; justify-content: flex-end; gap: 10px; margin-top: 10px;">
                <button type="button" onclick="closeAddProductModal()" style="padding: 9px 18px; border-radius: 6px; border: 1px solid #cbd5e1; background: #fff; cursor: pointer; font-size: 13.5px; font-weight: 500;">Cancel</button>
                <button type="submit" class="btn-primary-action" style="padding: 9px 20px;">Save Product</button>
            </div>
        </form>
    </div>
</div>

</body>
</html>
