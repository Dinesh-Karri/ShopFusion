package com.shopfusion.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Serves informational and customer-support pages linked from the header and footer
 * so every navigation link renders a styled ShopFusion page instead of 404.
 */
@WebServlet(name = "InfoPageServlet", urlPatterns = {"/help", "/about", "/contact", "/privacy", "/terms", "/shipping"})
public class InfoPageServlet extends HttpServlet {

    private static final Map<String, PageContent> PAGES = Map.of(
            "/help", new PageContent(
                    "CUSTOMER SUPPORT",
                    "Help & Frequently Asked Questions",
                    "Everything you need to know about shopping, payments, order tracking, and returns at ShopFusion.",
                    List.of(
                            new Section("How do I track my order?", "Sign in to your account and visit My Orders or Track Order from the top navigation bar to view live status updates and order timelines."),
                            new Section("What payment methods are supported?", "ShopFusion accepts UPI, Visa, Mastercard, RuPay, and Net Banking through our secure Razorpay checkout."),
                            new Section("How do returns and cancellations work?", "Orders can be cancelled before shipment directly from your Order Details page. Eligible delivered items can be returned within 7 days.")
                    )
            ),
            "/about", new PageContent(
                    "OUR STORY",
                    "About ShopFusion",
                    "Fashion beyond borders — curating timeless wardrobe essentials, designer capsules, and modern everyday luxury.",
                    List.of(
                            new Section("Curated Quality", "Every garment and accessory featured on ShopFusion is selected for craftsmanship, fabric comfort, and lasting style."),
                            new Section("Trusted Brands", "We partner with iconic fashion houses and emerging independent labels across apparel, footwear, bags, and beauty.")
                    )
            ),
            "/contact", new PageContent(
                    "GET IN TOUCH",
                    "Contact Us",
                    "Have questions about sizing, orders, or styling? Our customer concierge team is ready to assist you.",
                    List.of(
                            new Section("Customer Concierge", "Email us at support@shopfusion.com or reach our support desk Monday through Saturday, 9:00 AM – 8:00 PM IST."),
                            new Section("Order Inquiries", "Include your Order Number (e.g., SF-...) for the fastest resolution on order updates or payment queries.")
                    )
            ),
            "/privacy", new PageContent(
                    "TRUST & SECURITY",
                    "Privacy Policy",
                    "Your privacy and payment security are foundational to the ShopFusion shopping experience.",
                    List.of(
                            new Section("Data Protection", "Personal account details, shipping addresses, and order records are used strictly to fulfill your orders and improve your experience."),
                            new Section("Secure Payments", "All online transactions are encrypted and processed via verified payment gateways without storing raw card credentials.")
                    )
            ),
            "/terms", new PageContent(
                    "POLICIES",
                    "Terms of Service",
                    "Guidelines governing the use of the ShopFusion marketplace, orders, pricing, and account responsibilities.",
                    List.of(
                            new Section("Orders & Availability", "Product availability and promotional pricing are subject to stock levels at the time of checkout confirmation."),
                            new Section("Account Security", "Customers are responsible for maintaining the confidentiality of their login credentials.")
                    )
            ),
            "/shipping", new PageContent(
                    "DELIVERY & CARE",
                    "Shipping & Returns",
                    "Fast, reliable nationwide delivery and hassle-free return support on eligible orders.",
                    List.of(
                            new Section("Standard Shipping", "Orders are typically processed within 24 hours and delivered within 3–5 business days across major cities."),
                            new Section("Easy Cancellations & Returns", "Pending or placed orders can be cancelled anytime prior to dispatch from your My Orders page.")
                    )
            )
    );

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        PageContent content = PAGES.getOrDefault(path, PAGES.get("/help"));

        request.setAttribute("pageEyebrow", content.getEyebrow());
        request.setAttribute("pageTitle", content.getTitle());
        request.setAttribute("pageSubtitle", content.getSubtitle());
        request.setAttribute("pageSections", content.getSections());

        request.getRequestDispatcher("/WEB-INF/views/common/info.jsp").forward(request, response);
    }

    public static class Section {
        private final String heading;
        private final String body;

        public Section(String heading, String body) {
            this.heading = heading;
            this.body = body;
        }

        public String getHeading() {
            return heading;
        }

        public String getBody() {
            return body;
        }
    }

    public static class PageContent {
        private final String eyebrow;
        private final String title;
        private final String subtitle;
        private final List<Section> sections;

        public PageContent(String eyebrow, String title, String subtitle, List<Section> sections) {
            this.eyebrow = eyebrow;
            this.title = title;
            this.subtitle = subtitle;
            this.sections = sections;
        }

        public String getEyebrow() {
            return eyebrow;
        }

        public String getTitle() {
            return title;
        }

        public String getSubtitle() {
            return subtitle;
        }

        public List<Section> getSections() {
            return sections;
        }
    }
}
