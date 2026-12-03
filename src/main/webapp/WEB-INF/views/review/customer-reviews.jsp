<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Reviews — ShopFusion</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/header.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/customer-reviews.css">
</head>
<body>

    <!-- Global Navigation Header -->
    <jsp:include page="/WEB-INF/views/common/header.jsp" />

    <main class="customer-reviews-container">
        <!-- Page Header & Breadcrumbs -->
        <header class="reviews-page-header">
            <div class="breadcrumb-trail">
                <a href="${pageContext.request.contextPath}/home">Home</a>
                <span class="breadcrumb-separator">/</span>
                <span class="breadcrumb-current">My Reviews</span>
            </div>
            <div class="page-title-row">
                <div>
                    <h1 class="page-title">My Product Reviews</h1>
                    <p class="page-subtitle">Track the moderation status and history of your product feedback</p>
                </div>
            </div>

            <!-- Stats Bar -->
            <div class="reviews-stats-bar">
                <div class="stat-card">
                    <span class="stat-value">${totalCount}</span>
                    <span class="stat-label">Total Reviews</span>
                </div>
                <div class="stat-card">
                    <span class="stat-value stat-pending">${pendingCount}</span>
                    <span class="stat-label">Awaiting Moderation</span>
                </div>
                <div class="stat-card">
                    <span class="stat-value stat-approved">${approvedCount}</span>
                    <span class="stat-label">Approved &amp; Published</span>
                </div>
                <c:if test="${rejectedCount > 0}">
                    <div class="stat-card">
                        <span class="stat-value stat-rejected">${rejectedCount}</span>
                        <span class="stat-label">Not Approved</span>
                    </div>
                </c:if>
            </div>
        </header>

        <!-- Reviews Content -->
        <section class="reviews-content-section">
            <c:choose>
                <%-- Empty State --%>
                <c:when test="${empty reviews}">
                    <div class="empty-reviews-card">
                        <div class="empty-icon-circle">
                            <svg viewBox="0 0 24 24" width="48" height="48" fill="none" stroke="currentColor" stroke-width="1.5">
                                <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                            </svg>
                        </div>
                        <h2>No Reviews Yet</h2>
                        <p>You haven't written any reviews yet. Share your experience with products you have received!</p>
                        <div class="empty-actions">
                            <a href="${pageContext.request.contextPath}/orders" class="btn-orders">View My Orders</a>
                            <a href="${pageContext.request.contextPath}/products" class="btn-explore">Browse Products</a>
                        </div>
                    </div>
                </c:when>

                <%-- Reviews List --%>
                <c:otherwise>
                    <div class="reviews-grid">
                        <c:forEach var="rev" items="${reviews}">
                            <article class="customer-review-card">
                                <!-- Card Header: Product & Status -->
                                <div class="card-product-header">
                                    <div class="product-thumb-container">
                                        <c:choose>
                                            <c:when test="${not empty rev.productImage}">
                                                <img src="${pageContext.request.contextPath}${rev.productImage}"
                                                     alt="<c:out value='${rev.productName}'/>"
                                                     class="product-thumb-img" />
                                            </c:when>
                                            <c:otherwise>
                                                <div class="product-thumb-placeholder">
                                                    <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="1.5">
                                                        <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
                                                        <circle cx="8.5" cy="8.5" r="1.5"/>
                                                        <polyline points="21 15 16 10 5 21"/>
                                                    </svg>
                                                </div>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>

                                    <div class="product-info-col">
                                        <h2 class="product-name">
                                            <a href="${pageContext.request.contextPath}/product?id=${rev.productId}">
                                                <c:out value="${rev.productName}" />
                                            </a>
                                        </h2>
                                        <div class="order-reference">
                                            <c:if test="${not empty rev.orderNumber}">
                                                <span class="verified-pill">
                                                    ✓ Verified Purchase (Order #${rev.orderNumber})
                                                </span>
                                            </c:if>
                                            <span class="review-date">
                                                Submitted on <fmt:formatDate value="${rev.createdAt}" pattern="MMM dd, yyyy" />
                                            </span>
                                        </div>
                                    </div>

                                    <div class="status-col">
                                        <c:choose>
                                            <c:when test="${rev.status == 'PENDING'}">
                                                <span class="badge-status badge-pending">
                                                    <span class="status-dot"></span> Pending Moderation
                                                </span>
                                            </c:when>
                                            <c:when test="${rev.status == 'APPROVED'}">
                                                <span class="badge-status badge-approved">
                                                    <span class="status-dot"></span> Published
                                                </span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge-status badge-rejected">
                                                    <span class="status-dot"></span> Not Approved
                                                </span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </div>

                                <!-- Card Body: Rating & Review Text -->
                                <div class="card-review-body">
                                    <div class="star-rating" aria-label="Rated ${rev.rating} out of 5 stars">
                                        <c:forEach begin="1" end="5" var="star">
                                            <span class="star ${star <= rev.rating ? 'filled' : ''}">★</span>
                                        </c:forEach>
                                        <span class="numeric-rating">${rev.rating} / 5</span>
                                    </div>

                                    <c:choose>
                                        <c:when test="${not empty rev.reviewText}">
                                            <p class="review-text-paragraph"><c:out value="${rev.reviewText}" /></p>
                                        </c:when>
                                        <c:otherwise>
                                            <p class="review-text-empty">Rating only, no written commentary.</p>
                                        </c:otherwise>
                                    </c:choose>

                                    <!-- Attached Review Photos -->
                                    <c:if test="${not empty rev.reviewImages}">
                                        <div class="review-photos-section">
                                            <div class="photos-title">Attached Photos (${rev.reviewImages.size()}):</div>
                                            <div class="photos-gallery">
                                                <c:forEach var="photo" items="${rev.reviewImages}">
                                                    <a href="${pageContext.request.contextPath}${photo.imageUrl}"
                                                       target="_blank"
                                                       rel="noopener noreferrer"
                                                       class="photo-thumbnail-link"
                                                       onclick="openPhotoModal('${pageContext.request.contextPath}${photo.imageUrl}', event)">
                                                        <img src="${pageContext.request.contextPath}${photo.imageUrl}"
                                                             alt="Review photo"
                                                             class="photo-thumbnail-img"
                                                             loading="lazy" />
                                                    </a>
                                                </c:forEach>
                                            </div>
                                        </div>
                                    </c:if>
                                </div>

                                <!-- Card Footer: Status explanation -->
                                <div class="card-status-footer">
                                    <c:choose>
                                        <c:when test="${rev.status == 'PENDING'}">
                                            <div class="status-explanation explanation-pending">
                                                <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
                                                    <circle cx="12" cy="12" r="10" fill="none" stroke="currentColor" stroke-width="2"/>
                                                    <path d="M12 6v6l4 2"/>
                                                </svg>
                                                <span>Your review has been received and is awaiting moderation by our quality team before being published.</span>
                                            </div>
                                        </c:when>
                                        <c:when test="${rev.status == 'APPROVED'}">
                                            <div class="status-explanation explanation-approved">
                                                <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
                                                    <path d="M12 2a10 10 0 100 20 10 10 0 000-20zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                                                </svg>
                                                <span>Your review is approved and visible to customers on the <a href="${pageContext.request.contextPath}/product?id=${rev.productId}#reviewsSection">product page</a>.</span>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="status-explanation explanation-rejected">
                                                <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
                                                    <circle cx="12" cy="12" r="10" fill="none" stroke="currentColor" stroke-width="2"/>
                                                    <line x1="15" y1="9" x2="9" y2="15"/>
                                                    <line x1="9" y1="9" x2="15" y2="15"/>
                                                </svg>
                                                <span>This review did not meet our customer review guidelines and was not approved.</span>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </article>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </main>

    <!-- Modal for Previewing Attached Photos -->
    <div id="photoLightboxModal" class="photo-modal" style="display: none;" onclick="closePhotoModal(event)">
        <div class="photo-modal-content" onclick="event.stopPropagation()">
            <button type="button" class="photo-modal-close" onclick="closePhotoModal(event)" aria-label="Close image">&times;</button>
            <img id="photoModalImg" src="" alt="Enlarged review photo" class="photo-modal-image" />
        </div>
    </div>

    <script>
        function openPhotoModal(imageUrl, event) {
            if (event) event.preventDefault();
            var modal = document.getElementById('photoLightboxModal');
            var img = document.getElementById('photoModalImg');
            if (modal && img) {
                img.src = imageUrl;
                modal.style.display = 'flex';
                document.body.style.overflow = 'hidden';
            }
        }

        function closePhotoModal(event) {
            if (event) event.preventDefault();
            var modal = document.getElementById('photoLightboxModal');
            var img = document.getElementById('photoModalImg');
            if (modal && img) {
                modal.style.display = 'none';
                img.src = '';
                document.body.style.overflow = '';
            }
        }

        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                closePhotoModal();
            }
        });
    </script>
</body>
</html>
