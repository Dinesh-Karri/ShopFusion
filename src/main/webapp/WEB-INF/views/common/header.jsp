<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<header class="sf-header">

    <!-- =====================================================
         MAIN HEADER
         ===================================================== -->

    <div class="sf-main-header">


        <!-- MENU BUTTON -->

        <button class="sf-menu-button"
                id="sfMenuToggleBtn"
                type="button"
                aria-label="Open menu">

            <svg viewBox="0 0 24 24"
                 aria-hidden="true">

                <path d="M4 6h16"/>
                <path d="M4 12h16"/>
                <path d="M4 18h16"/>

            </svg>

        </button>


        <!-- =================================================
             SHOPFUSION LOGO
             ================================================= -->

        <a href="${pageContext.request.contextPath}/home"
           class="sf-logo">

            <span class="sf-logo-main">
                Shop<span>Fusion</span>
            </span>

            <span class="sf-logo-tagline">
                FASHION&nbsp;&nbsp; BEYOND&nbsp;&nbsp; BORDERS
            </span>

        </a>


        <!-- =================================================
             SEARCH BAR
             ================================================= -->

        <form class="sf-search"
              action="${pageContext.request.contextPath}/products"
              method="get">

            <svg class="sf-search-icon"
                 viewBox="0 0 24 24"
                 aria-hidden="true">

                <circle cx="11" cy="11" r="7"/>
                <path d="M16.5 16.5L21 21"/>

            </svg>


            <input
                    type="text"
                    name="search"
                    placeholder="Search for products, brands and more..."
                    autocomplete="off"
            />


            <button type="submit"
                    class="sf-search-button"
                    aria-label="Search">

                <svg viewBox="0 0 24 24"
                     aria-hidden="true">

                    <circle cx="11" cy="11" r="7"/>
                    <path d="M16.5 16.5L21 21"/>

                </svg>

            </button>

        </form>


        <!-- =================================================
             HEADER ACTIONS
             ================================================= -->

        <div class="sf-actions">


            <!-- ACCOUNT / USER MENU -->
            <c:choose>
                <c:when test="${not empty sessionScope.loggedInUser}">
                    <div class="sf-user-dropdown-container">
                        <button type="button" class="sf-action sf-user-trigger" aria-haspopup="true" aria-expanded="false">
                            <svg viewBox="0 0 24 24" aria-hidden="true">
                                <circle cx="12" cy="8" r="4"/>
                                <path d="M4 21c.8-4 3.5-6 8-6s7.2 2 8 6"/>
                            </svg>
                            <span class="sf-user-name"><c:out value="${sessionScope.loggedInUser.firstName}"/></span>
                            <svg class="sf-small-chevron" viewBox="0 0 24 24" aria-hidden="true">
                                <path d="M6 9l6 6 6-6"/>
                            </svg>
                        </button>
                        <div class="sf-user-dropdown-menu">
                            <div class="sf-user-dropdown-header">
                                <div class="sf-user-avatar">
                                    <c:out value="${not empty sessionScope.loggedInUser.firstName ? sessionScope.loggedInUser.firstName.substring(0, 1).toUpperCase() : 'U'}"/>
                                </div>
                                <div class="sf-user-info">
                                    <div class="sf-user-fullname"><c:out value="${sessionScope.loggedInUser.name}"/></div>
                                    <div class="sf-user-email"><c:out value="${sessionScope.loggedInUser.email}"/></div>
                                </div>
                            </div>
                            <div class="sf-user-dropdown-divider"></div>
                            <a href="${pageContext.request.contextPath}/orders" class="sf-user-dropdown-item">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                                    <path d="M6 2L3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4z"/>
                                    <line x1="3" y1="6" x2="21" y2="6"/>
                                    <path d="M16 10a4 4 0 0 1-8 0"/>
                                </svg>
                                <span>My Orders</span>
                            </a>
                            <a href="${pageContext.request.contextPath}/reviews" class="sf-user-dropdown-item">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                                    <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                                </svg>
                                <span>My Reviews</span>
                            </a>
                            <a href="${pageContext.request.contextPath}/wishlist" class="sf-user-dropdown-item">

                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                                    <path d="M20.8 8.8c0 5.5-8.8 10.2-8.8 10.2S3.2 14.3 3.2 8.8A4.8 4.8 0 0 1 12 6.2a4.8 4.8 0 0 1 8.8 2.6z"/>
                                </svg>
                                <span>My Wishlist</span>
                            </a>
                            <c:if test="${sessionScope.loggedInUser.admin}">
                                <a href="${pageContext.request.contextPath}/admin" class="sf-user-dropdown-item sf-admin-item">
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                                        <rect x="3" y="3" width="7" height="7"/>
                                        <rect x="14" y="3" width="7" height="7"/>
                                        <rect x="14" y="14" width="7" height="7"/>
                                        <rect x="3" y="14" width="7" height="7"/>
                                    </svg>
                                    <span>Admin Panel</span>
                                </a>
                            </c:if>
                            <div class="sf-user-dropdown-divider"></div>
                            <a href="${pageContext.request.contextPath}/auth/logout" class="sf-user-dropdown-item sf-logout-item">
                                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
                                    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
                                    <polyline points="16 17 21 12 16 7"/>
                                    <line x1="21" y1="12" x2="9" y2="12"/>
                                </svg>
                                <span>Sign Out</span>
                            </a>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/auth/login" class="sf-action">
                        <svg viewBox="0 0 24 24" aria-hidden="true">
                            <circle cx="12" cy="8" r="4"/>
                            <path d="M4 21c.8-4 3.5-6 8-6s7.2 2 8 6"/>
                        </svg>
                        <span>Sign In</span>
                        <svg class="sf-small-chevron" viewBox="0 0 24 24" aria-hidden="true">
                            <path d="M6 9l6 6 6-6"/>
                        </svg>
                    </a>
                </c:otherwise>
            </c:choose>


            <!-- WISHLIST -->

            <a href="${pageContext.request.contextPath}/wishlist"
               class="sf-action sf-action-with-badge"
               id="headerWishlistLink">

                <svg viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M20.8 8.8c0 5.5-8.8 10.2-8.8 10.2S3.2 14.3 3.2 8.8A4.8 4.8 0 0 1 12 6.2a4.8 4.8 0 0 1 8.8 2.6z"/>

                </svg>

                <span>Wishlist</span>

                <span class="sf-badge" id="headerWishlistBadge" style="${empty sessionScope.wishlistItemCount || sessionScope.wishlistItemCount <= 0 ? 'display: none;' : ''}">${not empty sessionScope.wishlistItemCount && sessionScope.wishlistItemCount > 0 ? sessionScope.wishlistItemCount : ''}</span>

            </a>


            <!-- CART -->

            <a href="${pageContext.request.contextPath}/cart"
               class="sf-action sf-action-with-badge">

                <svg viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M4 5h2l2 11h10l2-8H7"/>

                    <circle cx="10" cy="20" r="1.5"/>

                    <circle cx="18" cy="20" r="1.5"/>

                </svg>

                <span>Cart</span>

                <span class="sf-badge" id="headerCartBadge" style="${empty sessionScope.cartItemCount || sessionScope.cartItemCount <= 0 ? 'display: none;' : ''}">${not empty sessionScope.cartItemCount && sessionScope.cartItemCount > 0 ? sessionScope.cartItemCount : ''}</span>

            </a>

        </div>

    </div>


    <!-- =====================================================
         CATEGORY NAVIGATION
         ===================================================== -->

    <nav class="sf-category-nav">


        <!-- LEFT NAVIGATION -->

        <div class="sf-nav-left">


            <!-- HOME -->

            <a href="${pageContext.request.contextPath}/home"
               class="sf-nav-link">

                <span>Home</span>

            </a>


            <!-- MEN -->

            <a href="${pageContext.request.contextPath}/products?category=men"
               class="sf-nav-link">

                <span>Men</span>

                <svg class="sf-nav-chevron"
                     viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M6 9l6 6 6-6"/>

                </svg>

            </a>


            <!-- WOMEN -->

            <a href="${pageContext.request.contextPath}/products?category=women"
               class="sf-nav-link">

                <span>Women</span>

                <svg class="sf-nav-chevron"
                     viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M6 9l6 6 6-6"/>

                </svg>

            </a>


            <!-- KIDS -->

            <a href="${pageContext.request.contextPath}/products?category=kids"
               class="sf-nav-link">

                <span>Kids</span>

                <svg class="sf-nav-chevron"
                     viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M6 9l6 6 6-6"/>

                </svg>

            </a>


            <!-- BEAUTY -->

            <a href="${pageContext.request.contextPath}/products?category=beauty"
               class="sf-nav-link">

                <span>Beauty</span>

                <svg class="sf-nav-chevron"
                     viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M6 9l6 6 6-6"/>

                </svg>

            </a>


            <!-- BRANDS -->

            <a href="${pageContext.request.contextPath}/brands"
               class="sf-nav-link">

                <span>Brands</span>

                <svg class="sf-nav-chevron"
                     viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M6 9l6 6 6-6"/>

                </svg>

            </a>


            <!-- COLLECTIONS -->

            <a href="${pageContext.request.contextPath}/collections"
               class="sf-nav-link">

                <span>Collections</span>

                <svg class="sf-nav-chevron"
                     viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M6 9l6 6 6-6"/>

                </svg>

            </a>


            <!-- DEALS -->

            <a href="${pageContext.request.contextPath}/deals"
               class="sf-nav-link">

                <span>Deals</span>

                <svg class="sf-nav-chevron"
                     viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M6 9l6 6 6-6"/>

                </svg>

            </a>

        </div>


        <!-- =================================================
             RIGHT NAVIGATION
             ================================================= -->

        <div class="sf-nav-right">


            <!-- TRACK ORDER -->

            <a href="${pageContext.request.contextPath}/orders/track"
               class="sf-utility-link">

                <svg viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M12 3l8 4.5v9L12 21l-8-4.5v-9z"/>

                    <path d="M4 7.5L12 12l8-4.5"/>

                    <path d="M12 12v9"/>

                </svg>

                <span>Track Order</span>

            </a>


            <span class="sf-utility-divider"></span>


            <!-- HELP -->

            <a href="${pageContext.request.contextPath}/help"
               class="sf-utility-link">

                <svg viewBox="0 0 24 24"
                     aria-hidden="true">

                    <path d="M4 13v-2a8 8 0 0 1 16 0v2"/>

                    <path d="M4 13h3v6H5a1 1 0 0 1-1-1z"/>

                    <path d="M20 13h-3v6h2a1 1 0 0 1 1-1z"/>

                    <path d="M12 21h3"/>

                </svg>

                <span>Help</span>

            </a>

        </div>

    </nav>

</header>

<!-- =====================================================
     SHOPFUSION SLIDE-OVER NAVIGATION DRAWER
     Theme: ShopFusion Luxury E-Commerce (#c45f68)
===================================================== -->
<style>
/* Drawer Backdrop Overlay */
.sf-drawer-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
    background: rgba(15, 23, 42, 0.55);
    backdrop-filter: blur(4px);
    z-index: 99998;
    opacity: 0;
    visibility: hidden;
    transition: opacity 0.3s cubic-bezier(0.16, 1, 0.3, 1), visibility 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.sf-drawer-overlay.active {
    opacity: 1;
    visibility: visible;
}

/* Slide Drawer Container */
.sf-drawer {
    position: fixed;
    top: 0;
    left: 0;
    width: 330px;
    max-width: 85vw;
    height: 100vh;
    background: #ffffff;
    box-shadow: 10px 0 40px rgba(0, 0, 0, 0.2);
    z-index: 99999;
    transform: translateX(-100%);
    transition: transform 0.35s cubic-bezier(0.16, 1, 0.3, 1);
    display: flex;
    flex-direction: column;
    overflow: hidden;
    visibility: hidden;
}

.sf-drawer.active {
    transform: translateX(0);
    visibility: visible;
}

/* Drawer Header */
.sf-drawer-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 22px 24px;
    border-bottom: 1px solid #f1f5f9;
    background: #ffffff;
}

.sf-drawer-logo {
    display: flex;
    flex-direction: column;
    text-decoration: none;
}

.sf-drawer-logo-main {
    font-family: Georgia, 'Times New Roman', serif;
    font-size: 24px;
    font-weight: 700;
    color: #171717;
    line-height: 1;
}

.sf-drawer-logo-main span {
    color: #c45f68;
}

.sf-drawer-logo-tagline {
    font-size: 8.5px;
    letter-spacing: 2px;
    font-weight: 700;
    color: #94a3b8;
    margin-top: 5px;
    text-transform: uppercase;
}

.sf-drawer-close-btn {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    border: 1px solid #e2e8f0;
    background: #f8fafc;
    color: #64748b;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    transition: all 0.2s ease;
    padding: 0;
}

.sf-drawer-close-btn:hover {
    background: #fef2f2;
    color: #c45f68;
    border-color: #fecaca;
    transform: rotate(90deg);
}

.sf-drawer-close-btn svg {
    width: 18px;
    height: 18px;
}

/* Drawer Body (Scrollable) */
.sf-drawer-body {
    flex: 1;
    overflow-y: auto;
    padding: 16px 0;
    -webkit-overflow-scrolling: touch;
}

/* Section Dividers */
.sf-drawer-section {
    padding: 6px 0 10px 0;
    border-bottom: 1px solid #f8fafc;
}

.sf-drawer-section-title {
    display: block;
    font-size: 11px;
    font-weight: 700;
    text-transform: uppercase;
    letter-spacing: 1.5px;
    color: #c45f68;
    padding: 8px 24px 6px 24px;
}

/* Navigation Links */
.sf-drawer-nav-item {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 11px 24px;
    color: #334155;
    text-decoration: none;
    font-size: 14.5px;
    font-weight: 500;
    transition: all 0.2s ease;
    border-left: 3px solid transparent;
}

.sf-drawer-nav-left {
    display: flex;
    align-items: center;
    gap: 12px;
}

.sf-drawer-nav-item svg.sf-drawer-icon {
    width: 18px;
    height: 18px;
    color: #94a3b8;
    transition: color 0.2s ease;
}

.sf-drawer-nav-item svg.sf-drawer-arrow {
    width: 14px;
    height: 14px;
    color: #cbd5e1;
    transition: transform 0.2s ease, color 0.2s ease;
}

.sf-drawer-nav-item:hover {
    background: #fdf8f8;
    color: #c45f68;
    border-left-color: #c45f68;
}

.sf-drawer-nav-item:hover svg.sf-drawer-icon {
    color: #c45f68;
}

.sf-drawer-nav-item:hover svg.sf-drawer-arrow {
    color: #c45f68;
    transform: translateX(3px);
}

/* User Account Footer in Drawer */
.sf-drawer-footer {
    padding: 16px 24px;
    background: #fdf8f8;
    border-top: 1px solid #f5e8e8;
}

.sf-drawer-btn-primary {
    width: 100%;
    height: 44px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    background: linear-gradient(135deg, #c45f68 0%, #aa4d56 100%);
    color: #ffffff;
    text-decoration: none;
    border-radius: 10px;
    font-size: 14px;
    font-weight: 600;
    box-shadow: 0 4px 12px rgba(196, 95, 104, 0.3);
    transition: all 0.2s ease;
}

.sf-drawer-btn-primary:hover {
    background: linear-gradient(135deg, #d36b74 0%, #b8545e 100%);
    box-shadow: 0 6px 16px rgba(196, 95, 104, 0.45);
    transform: translateY(-1px);
}

.sf-drawer-user-info {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
}

.sf-drawer-avatar {
    width: 38px;
    height: 38px;
    border-radius: 50%;
    background: #c45f68;
    color: #ffffff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 15px;
    font-weight: 700;
}

.sf-drawer-user-meta {
    display: flex;
    flex-direction: column;
}

.sf-drawer-user-name {
    font-size: 13.5px;
    font-weight: 600;
    color: #1e293b;
}

.sf-drawer-user-email {
    font-size: 11.5px;
    color: #64748b;
}
</style>

<!-- Mobile Slide Navigation Drawer -->
<div class="sf-drawer-overlay" id="sfDrawerOverlay"></div>
<aside class="sf-drawer" id="sfDrawer" aria-label="Mobile Navigation Menu">
    <div class="sf-drawer-header">
        <a href="${pageContext.request.contextPath}/home" class="sf-drawer-logo">
            <span class="sf-drawer-logo-main">Shop<span>Fusion</span></span>
            <span class="sf-drawer-logo-tagline">FASHION BEYOND BORDERS</span>
        </a>
        <button type="button" class="sf-drawer-close-btn" id="sfDrawerCloseBtn" aria-label="Close menu">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <line x1="18" y1="6" x2="6" y2="18"></line>
                <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
        </button>
    </div>

    <div class="sf-drawer-body">
        <!-- Categories Section -->
        <div class="sf-drawer-section">
            <span class="sf-drawer-section-title">Categories</span>
            
            <a href="${pageContext.request.contextPath}/products?category=men" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>
                    <span>Men's Fashion</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>
            
            <a href="${pageContext.request.contextPath}/products?category=women" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2a5 5 0 0 1 5 5c0 2.3-1.5 4.3-3.6 4.9l.6 6.1H10l.6-6.1C8.5 11.3 7 9.3 7 7a5 5 0 0 1 5-5z"/></svg>
                    <span>Women's Fashion</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/products?category=kids" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="8" r="4"/><path d="M6 20v-2a4 4 0 0 1 4-4h4a4 4 0 0 1 4 4v2"/></svg>
                    <span>Kids & Baby</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/products?category=beauty" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/></svg>
                    <span>Beauty & Care</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/products?category=footwear" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 17h18v2H3zM4 14l2-8h4l1 3h6l1-3h2l2 8H4z"/></svg>
                    <span>Footwear</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/products?category=bags" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="7" width="18" height="14" rx="2"/><path d="M8 7V5a4 4 0 0 1 8 0v2"/></svg>
                    <span>Bags & Luggage</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/products?category=accessories" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="7"/><polyline points="12 9 12 12 13.5 13.5"/></svg>
                    <span>Accessories</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/products?category=sports" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><path d="M12 2a14.5 14.5 0 0 0 0 20M2 12a14.5 14.5 0 0 0 20 0"/></svg>
                    <span>Sports & Active</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>
        </div>

        <!-- Explore Section -->
        <div class="sf-drawer-section">
            <span class="sf-drawer-section-title">Explore Store</span>
            
            <a href="${pageContext.request.contextPath}/products" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>
                    <span>All Products</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/brands" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/><line x1="7" y1="7" x2="7.01" y2="7"/></svg>
                    <span>Top Brands</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/deals" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/></svg>
                    <span>Deals & Offers</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>

            <a href="${pageContext.request.contextPath}/orders/track" class="sf-drawer-nav-item">
                <span class="sf-drawer-nav-left">
                    <svg class="sf-drawer-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>
                    <span>Track Order</span>
                </span>
                <svg class="sf-drawer-arrow" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polyline points="9 18 15 12 9 6"/></svg>
            </a>
        </div>
    </div>

    <!-- Account Footer in Drawer -->
    <div class="sf-drawer-footer">
        <c:choose>
            <c:when test="${not empty sessionScope.loggedInUser}">
                <div class="sf-drawer-user-info">
                    <div class="sf-drawer-avatar">
                        ${not empty sessionScope.loggedInUser.name ? sessionScope.loggedInUser.name.substring(0, 1).toUpperCase() : 'U'}
                    </div>
                    <div class="sf-drawer-user-meta">
                        <span class="sf-drawer-user-name">${sessionScope.loggedInUser.name}</span>
                        <span class="sf-drawer-user-email">${sessionScope.loggedInUser.email}</span>
                    </div>
                </div>
                <div style="display: flex; gap: 8px;">
                    <a href="${pageContext.request.contextPath}/orders" style="flex: 1; text-align: center; padding: 9px; border-radius: 8px; border: 1px solid #e2e8f0; background: #fff; color: #1e293b; font-size: 13px; font-weight: 600; text-decoration: none;">My Orders</a>
                    <a href="${pageContext.request.contextPath}/auth/logout" style="flex: 1; text-align: center; padding: 9px; border-radius: 8px; border: 1px solid #fecaca; background: #fff; color: #dc2626; font-size: 13px; font-weight: 600; text-decoration: none;">Sign Out</a>
                </div>
                <c:if test="${sessionScope.loggedInUser.admin}">
                    <a href="${pageContext.request.contextPath}/admin" style="display: block; text-align: center; margin-top: 8px; padding: 9px; border-radius: 8px; background: #7c3aed; color: #fff; font-size: 13px; font-weight: 600; text-decoration: none;">Admin Portal</a>
                </c:if>
            </c:when>
            <c:otherwise>
                <a href="${pageContext.request.contextPath}/auth/login" class="sf-drawer-btn-primary">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" style="width: 17px; height: 17px;"><path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"/><polyline points="10 17 15 12 10 7"/><line x1="15" y1="12" x2="3" y2="12"/></svg>
                    <span>Sign In to ShopFusion</span>
                </a>
            </c:otherwise>
        </c:choose>
    </div>
</aside>

<script>
    (function () {
        function initDrawer() {
            const toggleBtn = document.getElementById("sfMenuToggleBtn");
            const drawer = document.getElementById("sfDrawer");
            const overlay = document.getElementById("sfDrawerOverlay");
            const closeBtn = document.getElementById("sfDrawerCloseBtn");

            if (!toggleBtn || !drawer || !overlay) return;

            function openDrawer(e) {
                if (e) e.preventDefault();
                drawer.classList.add("active");
                overlay.classList.add("active");
                document.body.style.overflow = "hidden";
            }

            function closeDrawer(e) {
                if (e) e.preventDefault();
                drawer.classList.remove("active");
                overlay.classList.remove("active");
                document.body.style.overflow = "";
            }

            toggleBtn.onclick = openDrawer;
            if (closeBtn) closeBtn.onclick = closeDrawer;
            overlay.onclick = closeDrawer;

            document.addEventListener("keydown", function (e) {
                if (e.key === "Escape" && drawer.classList.contains("active")) {
                    closeDrawer();
                }
            });
        }

        if (document.readyState === "loading") {
            document.addEventListener("DOMContentLoaded", initDrawer);
        } else {
            initDrawer();
        }

        // Dynamic Navbar Active Indicator
        function initNavActive() {
            const currentPath = window.location.pathname;
            const currentSearch = window.location.search.toLowerCase();
            const navLinks = document.querySelectorAll(".sf-nav-left .sf-nav-link");

            let matched = false;
            navLinks.forEach(function (link) {
                link.classList.remove("active");
                const href = link.getAttribute("href") || "";
                
                if (href.includes("?category=") && currentSearch.includes(href.split("?")[1].toLowerCase())) {
                    link.classList.add("active");
                    matched = true;
                } else if (href.includes("/brands") && currentPath.includes("/brands")) {
                    link.classList.add("active");
                    matched = true;
                } else if (href.includes("/collections") && currentPath.includes("/collections")) {
                    link.classList.add("active");
                    matched = true;
                } else if (href.includes("/deals") && currentPath.includes("/deals")) {
                    link.classList.add("active");
                    matched = true;
                }
            });

            if (!matched && (currentPath.endsWith("/home") || currentPath.endsWith("/shopfusion/") || currentPath.endsWith("/shopfusion"))) {
                const homeLink = document.querySelector('.sf-nav-left a[href*="/home"]');
                if (homeLink) homeLink.classList.add("active");
            }
        }

        if (document.readyState === "loading") {
            document.addEventListener("DOMContentLoaded", initNavActive);
        } else {
            initNavActive();
        }
    })();
</script>
