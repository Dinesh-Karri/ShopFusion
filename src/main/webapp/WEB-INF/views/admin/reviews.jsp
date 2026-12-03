<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="${sessionScope.csrfToken}">
    <title>Review Moderation — ShopFusion Admin</title>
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
                <span class="bc-current">Review Moderation</span>
            </nav>
            <h1 class="admin-page-title">Review Moderation Queue</h1>
            <p class="admin-page-subtitle">Inspect customer reviews and approve or reject submissions before they appear publicly.</p>
        </div>
        <div class="admin-badge-box">
            <span class="pending-count-badge" id="pendingCountBadge">
                ${pendingCount} Pending
            </span>
        </div>
    </div>

    <jsp:include page="admin-nav.jsp">
        <jsp:param name="activeTab" value="reviews"/>
    </jsp:include>

    <!-- Alert / Toast Container -->
    <div id="adminAlertBox" class="admin-alert" style="display: none;"></div>

    <c:choose>
        <c:when test="${empty pendingReviews}">
            <div class="admin-empty-card" id="emptyQueueCard">
                <div class="empty-icon">&#10003;</div>
                <h2>Queue is Clean!</h2>
                <p>There are no reviews currently awaiting moderation. New customer reviews will appear here automatically.</p>
            </div>
        </c:when>

        <c:otherwise>
            <div class="admin-table-card" id="reviewsTableCard">
                <table class="admin-data-table" id="moderationTable">
                    <thead>
                        <tr>
                            <th scope="col">ID</th>
                            <th scope="col">Product</th>
                            <th scope="col">Customer</th>
                            <th scope="col">Rating</th>
                            <th scope="col">Review Text</th>
                            <th scope="col">Photos</th>
                            <th scope="col">Date</th>
                            <th scope="col" class="th-actions">Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach items="${pendingReviews}" var="rev">
                            <tr id="review-row-${rev.id}" class="review-row">
                                <td class="cell-id">#${rev.id}</td>
                                <td class="cell-product">
                                    <div class="product-title-wrap">
                                        <a href="${pageContext.request.contextPath}/product?id=${rev.productId}" target="_blank" class="product-link">
                                            <c:out value="${not empty rev.productName ? rev.productName : 'Product #'.concat(rev.productId)}" />
                                        </a>
                                        <c:if test="${rev.verifiedPurchase}">
                                            <span class="verified-pill" title="Verified buyer (Order: ${rev.orderNumber})">&#10003; Verified</span>
                                        </c:if>
                                    </div>
                                </td>
                                <td class="cell-customer">
                                    <div class="customer-info">
                                        <span class="customer-name"><c:out value="${rev.userName}" /></span>
                                        <span class="customer-email"><c:out value="${rev.maskedEmail}" /></span>
                                    </div>
                                </td>
                                <td class="cell-rating">
                                    <div class="stars-display" aria-label="${rev.rating} out of 5 stars">
                                        <c:forEach begin="1" end="5" var="star">
                                            <span class="star ${star <= rev.rating ? 'filled' : ''}">&#9733;</span>
                                        </c:forEach>
                                    </div>
                                </td>
                                <td class="cell-text">
                                    <div class="review-snippet" title="${rev.reviewText}">
                                        <c:choose>
                                            <c:when test="${not empty rev.reviewText}">
                                                <c:out value="${rev.reviewText.length() > 90 ? rev.reviewText.substring(0, 90).concat('...') : rev.reviewText}" />
                                            </c:when>
                                            <c:otherwise>
                                                <em class="no-text-label">Rating only (no text)</em>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </td>
                                <td class="cell-photos">
                                    <c:choose>
                                        <c:when test="${not empty rev.reviewImages}">
                                            <span class="photos-count-badge" title="${rev.reviewImages.size()} photo(s) attached">
                                                &#128247; ${rev.reviewImages.size()}
                                            </span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="no-photos-label">—</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="cell-date">
                                    <fmt:formatDate value="${rev.createdAt}" pattern="MMM dd, yyyy" />
                                </td>
                                <td class="cell-actions">
                                    <div class="btn-actions-group">
                                        <button type="button" class="btn-action btn-view" onclick="openDetailsModal(${rev.id})" title="Inspect review details">
                                            View
                                        </button>
                                        <button type="button" class="btn-action btn-approve" onclick="moderateReview(${rev.id}, 'approve')" title="Approve review">
                                            Approve
                                        </button>
                                        <button type="button" class="btn-action btn-reject" onclick="confirmReject(${rev.id})" title="Reject review">
                                            Reject
                                        </button>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<!-- Review Inspection Modal -->
<div id="detailsModal" class="admin-modal" style="display: none;" role="dialog" aria-modal="true" aria-labelledby="modalTitle">
    <div class="modal-backdrop" onclick="closeDetailsModal()"></div>
    <div class="modal-dialog">
        <div class="modal-header">
            <h3 id="modalTitle">Review Inspection</h3>
            <button type="button" class="modal-close-btn" onclick="closeDetailsModal()" aria-label="Close modal">&times;</button>
        </div>
        <div class="modal-body" id="modalBody">
            <div class="modal-loading-spinner">Loading review details...</div>
        </div>
        <div class="modal-footer" id="modalFooter">
            <button type="button" class="btn-modal-cancel" onclick="closeDetailsModal()">Close</button>
            <button type="button" class="btn-action btn-reject" id="modalRejectBtn">Reject</button>
            <button type="button" class="btn-action btn-approve" id="modalApproveBtn">Approve</button>
        </div>
    </div>
</div>

<script>
document.addEventListener("DOMContentLoaded", function () {
    const csrfToken = document.querySelector('meta[name="csrf-token"]') ?
            document.querySelector('meta[name="csrf-token"]').getAttribute('content') : '';

    window.openDetailsModal = function (reviewId) {
        const modal = document.getElementById("detailsModal");
        const body = document.getElementById("modalBody");
        modal.style.display = "block";
        body.innerHTML = '<div class="modal-loading-spinner">Loading review details...</div>';

        fetch("${pageContext.request.contextPath}/admin/reviews/details?id=" + reviewId)
            .then(res => res.json())
            .then(data => {
                if (!data.success) {
                    body.innerHTML = '<div class="admin-alert alert-error">' + (data.message || 'Unable to load details.') + '</div>';
                    return;
                }

                let starsHtml = '';
                for (let s = 1; s <= 5; s++) {
                    starsHtml += '<span class="star ' + (s <= data.rating ? 'filled' : '') + '">&#9733;</span>';
                }

                let imagesHtml = '';
                if (data.images && data.images.length > 0) {
                    imagesHtml = '<div class="modal-images-gallery">';
                    data.images.forEach(img => {
                        imagesHtml += '<a href="${pageContext.request.contextPath}' + img.imageUrl + '" target="_blank" class="modal-img-thumb">' +
                                      '<img src="${pageContext.request.contextPath}' + img.imageUrl + '" alt="Attached photo">' +
                                      '</a>';
                    });
                    imagesHtml += '</div>';
                } else {
                    imagesHtml = '<p class="modal-field-note">No photos attached.</p>';
                }

                body.innerHTML =
                    '<div class="modal-detail-grid">' +
                        '<div class="detail-row"><span class="detail-label">Review ID:</span> <strong>#' + data.id + '</strong></div>' +
                        '<div class="detail-row"><span class="detail-label">Product:</span> <strong>' + data.productName + '</strong> (ID: ' + data.productId + ')</div>' +
                        '<div class="detail-row"><span class="detail-label">Customer:</span> ' + data.userName + ' (' + data.userEmail + ')</div>' +
                        '<div class="detail-row"><span class="detail-label">Order:</span> ' + (data.orderNumber ? data.orderNumber : 'N/A') + ' ' + (data.verifiedPurchase ? '<span class="verified-pill">&#10003; Verified Purchase</span>' : '') + '</div>' +
                        '<div class="detail-row"><span class="detail-label">Submitted:</span> ' + data.createdAt + '</div>' +
                        '<div class="detail-row"><span class="detail-label">Rating:</span> <div class="stars-display">' + starsHtml + ' (' + data.rating + '/5)</div></div>' +
                        '<div class="detail-section">' +
                            '<span class="detail-label">Review Text:</span>' +
                            '<div class="modal-review-text">' + (data.reviewText ? data.reviewText : '<em>No text provided.</em>') + '</div>' +
                        '</div>' +
                        '<div class="detail-section">' +
                            '<span class="detail-label">Attached Photos (' + (data.images ? data.images.length : 0) + '):</span>' +
                            imagesHtml +
                        '</div>' +
                    '</div>';

                // Wire modal action buttons
                const appBtn = document.getElementById("modalApproveBtn");
                const rejBtn = document.getElementById("modalRejectBtn");
                if (appBtn) appBtn.onclick = function () { closeDetailsModal(); moderateReview(data.id, 'approve'); };
                if (rejBtn) rejBtn.onclick = function () { closeDetailsModal(); confirmReject(data.id); };
            })
            .catch(err => {
                body.innerHTML = '<div class="admin-alert alert-error">Network error loading review details.</div>';
            });
    };

    window.closeDetailsModal = function () {
        const modal = document.getElementById("detailsModal");
        if (modal) modal.style.display = "none";
    };

    window.confirmReject = function (reviewId) {
        if (confirm("Are you sure you want to REJECT Review #" + reviewId + "?\n\nRejected reviews will NOT be published to the store.")) {
            moderateReview(reviewId, 'reject');
        }
    };

    window.moderateReview = function (reviewId, action) {
        const row = document.getElementById("review-row-" + reviewId);
        if (row) {
            row.style.opacity = "0.5";
            row.querySelectorAll("button").forEach(b => b.disabled = true);
        }

        const endpoint = action === 'approve' ?
            "${pageContext.request.contextPath}/admin/reviews/approve" :
            "${pageContext.request.contextPath}/admin/reviews/reject";

        const params = new URLSearchParams();
        params.append("id", reviewId);

        fetch(endpoint, {
            method: "POST",
            headers: {
                "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8",
                "X-CSRF-Token": csrfToken
            },
            body: params.toString()
        })
        .then(res => res.json())
        .then(data => {
            if (data.success) {
                showAlert(data.message, "success");
                if (row) row.remove();
                decrementPendingCount();
            } else {
                showAlert(data.message || "Failed to moderate review.", "error");
                if (row) {
                    row.style.opacity = "1";
                    row.querySelectorAll("button").forEach(b => b.disabled = false);
                }
            }
        })
        .catch(err => {
            showAlert("An unexpected network error occurred while moderating review #" + reviewId, "error");
            if (row) {
                row.style.opacity = "1";
                row.querySelectorAll("button").forEach(b => b.disabled = false);
            }
        });
    };

    function decrementPendingCount() {
        const badge = document.getElementById("pendingCountBadge");
        const tbody = document.querySelector("#moderationTable tbody");
        if (tbody && tbody.children.length === 0) {
            const tableCard = document.getElementById("reviewsTableCard");
            if (tableCard) {
                tableCard.innerHTML =
                    '<div class="admin-empty-card">' +
                    '<div class="empty-icon">&#10003;</div>' +
                    '<h2>Queue is Clean!</h2>' +
                    '<p>All pending reviews have been moderated successfully.</p>' +
                    '</div>';
            }
            if (badge) badge.textContent = "0 Pending";
        } else if (badge && tbody) {
            badge.textContent = tbody.children.length + " Pending";
        }
    }

    function showAlert(msg, type) {
        const box = document.getElementById("adminAlertBox");
        if (!box) return;
        box.textContent = msg;
        box.className = "admin-alert alert-" + type;
        box.style.display = "block";
        window.scrollTo({ top: 0, behavior: 'smooth' });
        setTimeout(() => { box.style.display = "none"; }, 6000);
    }
});
</script>

</body>
</html>
