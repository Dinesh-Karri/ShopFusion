<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<link rel="stylesheet" href="${pageContext.request.contextPath}/css/footer.css">

<footer class="sf-footer" role="contentinfo">
    <div class="sf-footer-container">
        <div class="sf-footer-grid">
            <!-- Brand Column -->
            <div class="sf-footer-col brand-col">
                <a href="${pageContext.request.contextPath}/home" class="sf-footer-logo">
                    Shop<span>Fusion</span>
                </a>
                <p class="sf-footer-about">
                    Your premier destination for curated fashion, premium quality garments, and timeless style. Designed for everyday comfort and modern elegance.
                </p>
                <div class="sf-footer-social">
                    <a href="#" class="sf-social-link" aria-label="ShopFusion on Instagram">
                        <svg viewBox="0 0 24 24" aria-hidden="true"><rect x="2" y="2" width="20" height="20" rx="5" ry="5"/><path d="M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z"/><line x1="17.5" y1="6.5" x2="17.51" y2="6.5"/></svg>
                    </a>
                    <a href="#" class="sf-social-link" aria-label="ShopFusion on Twitter">
                        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M23 3a10.9 10.9 0 0 1-3.14 1.53 4.48 4.48 0 0 0-7.86 3v1A10.66 10.66 0 0 1 3 4s-4 9 5 13a11.64 11.64 0 0 1-7 2c9 5 20 0 20-11.5a4.5 4.5 0 0 0-.08-.83A7.72 7.72 0 0 0 23 3z"/></svg>
                    </a>
                    <a href="#" class="sf-social-link" aria-label="ShopFusion on Facebook">
                        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M18 2h-3a5 5 0 0 0-5 5v3H7v4h3v8h4v-8h3l1-4h-4V7a1 1 0 0 1 1-1h3z"/></svg>
                    </a>
                </div>
            </div>

            <!-- Categories -->
            <div class="sf-footer-col">
                <h4>Shop</h4>
                <ul class="sf-footer-links">
                    <li><a href="${pageContext.request.contextPath}/products?category=men">Men</a></li>
                    <li><a href="${pageContext.request.contextPath}/products?category=women">Women</a></li>
                    <li><a href="${pageContext.request.contextPath}/products?category=kids">Kids</a></li>
                    <li><a href="${pageContext.request.contextPath}/products?category=beauty">Beauty</a></li>
                    <li><a href="${pageContext.request.contextPath}/categories">All Categories</a></li>
                    <li><a href="${pageContext.request.contextPath}/products">New Arrivals</a></li>
                </ul>
            </div>

            <!-- Customer Service -->
            <div class="sf-footer-col">
                <h4>Customer Service</h4>
                <ul class="sf-footer-links">
                    <li><a href="${pageContext.request.contextPath}/orders">Track Orders</a></li>
                    <li><a href="${pageContext.request.contextPath}/orders">Order History</a></li>
                    <li><a href="${pageContext.request.contextPath}/wishlist">My Wishlist</a></li>
                    <li><a href="${pageContext.request.contextPath}/cart">Shopping Cart</a></li>
                    <li><a href="${pageContext.request.contextPath}/reviews/customer">My Reviews</a></li>
                    <li><a href="${pageContext.request.contextPath}/help">Help & FAQs</a></li>
                </ul>
            </div>

            <!-- Information -->
            <div class="sf-footer-col">
                <h4>Company</h4>
                <ul class="sf-footer-links">
                    <li><a href="${pageContext.request.contextPath}/about">About Us</a></li>
                    <li><a href="${pageContext.request.contextPath}/contact">Contact Us</a></li>
                    <li><a href="${pageContext.request.contextPath}/privacy">Privacy Policy</a></li>
                    <li><a href="${pageContext.request.contextPath}/terms">Terms of Service</a></li>
                    <li><a href="${pageContext.request.contextPath}/shipping">Shipping & Returns</a></li>
                </ul>
            </div>

            <!-- Newsletter -->
            <div class="sf-footer-col newsletter-col">
                <h4>Stay Updated</h4>
                <p class="sf-newsletter-desc">
                    Subscribe for exclusive offers, new product launches, and seasonal collections.
                </p>
                <form class="sf-newsletter-form" onsubmit="event.preventDefault(); document.getElementById('sfNewsletterFeedback').style.display='block';">
                    <div class="sf-newsletter-input-group">
                        <input type="email" class="sf-newsletter-input" placeholder="Your email address" required aria-label="Email address for newsletter">
                        <button type="submit" class="sf-newsletter-btn">Subscribe</button>
                    </div>
                    <div class="sf-newsletter-feedback success" id="sfNewsletterFeedback" style="display: none;">
                        Thank you for subscribing!
                    </div>
                </form>
            </div>
        </div>

        <!-- Bottom bar -->
        <div class="sf-footer-bottom">
            <div class="sf-footer-copyright">
                &copy; 2026 ShopFusion Inc. All rights reserved. Premium Fashion Marketplace.
            </div>
            <div class="sf-footer-payments">
                <span class="sf-payment-badge">UPI</span>
                <span class="sf-payment-badge">Visa</span>
                <span class="sf-payment-badge">Mastercard</span>
                <span class="sf-payment-badge">RuPay</span>
                <span class="sf-payment-badge">Net Banking</span>
            </div>
        </div>
    </div>
</footer>
