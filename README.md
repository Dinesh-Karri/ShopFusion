# ShopFusion

**ShopFusion** is a full-stack Java fashion e-commerce web application built with **Jakarta EE (Servlets, JSP, JSTL)**, **MySQL**, **Razorpay**, and **Google Sign-In**, designed with responsive layouts for **laptop, tablet, and mobile** devices.

---

## Key Features

### Customer Storefront & Catalog
- **Dynamic Home Page**: Promotional hero carousel, scrollable category showcase, featured & trending products, curated collections, top brand partners, and recently viewed products.
- **Product Discovery**: Search products, browse by category or brand, view active deals & offers, and inspect product details with size/color variant selection and multi-image gallery.
- **Shopping Bag & Wishlist**: Persistent cart and wishlist management with live header item count badges and stock checks.

### Authentication & Security
- **Email/Password Auth**: Registration and sign-in powered by BCrypt (`jbcrypt`) password hashing and session-fixation protection (session rotation on login).
- **Sign in with Google**: Supports both **Google OAuth 2.0** (when Google Cloud credentials are configured) and a built-in interactive Google Account Chooser & consent flow for local development.
- **Route & Request Security**: `AuthenticationFilter`, `AdminFilter`, and `CsrfFilter` (`X-CSRF-Token` / `_csrf` constant-time validation via `CsrfUtil`).

### Checkout, Payments & Order Tracking
- **Checkout & Addresses**: Select a saved delivery address or add a new shipping address during checkout.
- **Razorpay Integration**: Order creation, client checkout verification, payment retry for pending orders, and server-to-server webhook handling (`/payment/webhook`).
- **My Orders & Tracking**: Customer order history, detailed receipts, 5-step order status timeline (`Placed → Confirmed → Processing → Shipped → Delivered`), and order cancellation.

### Verified Reviews & Admin Portal
- **Customer Reviews**: Verified buyers can submit star ratings, written reviews, and photo uploads; customers can track moderation status (`Pending`, `Approved`, `Rejected`) under **My Reviews**.
- **Admin Portal (`/admin`)**: Dashboard KPIs and audit logs, plus management views for **Products**, **Categories**, **Brands**, **Collections**, **Inventory**, **Orders** lifecycle transitions, and **Review Moderation**.

### Responsive UI
- Clean CSS breakpoints tailored for **desktop/laptop**, **tablet**, and **mobile** screens across storefront, catalog, cart, checkout, orders, auth, and admin pages.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language & Runtime | Java 21 |
| Web Framework | Jakarta Servlet 6.0, Jakarta JSP 3.1, JSTL 3.0, Jakarta EL 5.0 |
| App Server | Apache Tomcat 10.1.x |
| Database | MySQL 8.0+ (`mysql-connector-j` 9.4.0) |
| Security | `jbcrypt` 0.4, `CsrfFilter`, `AuthenticationFilter`, `AdminFilter` |
| Payments | Razorpay Checkout & Webhooks |
| Build Tool | Apache Maven (`war` packaging) |

---

## Project Structure

```text
ShopFusion/
├── pom.xml
└── src/main/
    ├── java/com/shopfusion/
    │   ├── controller/     # Servlets (/home, /products, /product, /cart, /checkout, /orders, /admin/*, /auth/*, etc.)
    │   ├── dao/            # DAO interfaces & JDBC implementations (dao/impl/)
    │   ├── filter/         # AuthenticationFilter, AdminFilter, CsrfFilter
    │   ├── listener/       # Application lifecycle listeners
    │   ├── model/          # Domain entities (User, Product, Brand, Category, Cart, Order, Payment, ProductReview, etc.)
    │   ├── service/        # Business logic interfaces & implementations (service/impl/)
    │   └── util/           # DBConnection, PasswordUtil, CsrfUtil, PaymentConfig, GoogleAuthConfig, RazorpayClient
    ├── resources/
    │   ├── db.properties.example
    │   ├── payment.properties.example
    │   └── google.properties.example
    └── webapp/
        ├── WEB-INF/
        │   ├── views/      # JSP templates (home, product, brand, collection, deal, cart, checkout, order, wishlist, review, auth, admin, common)
        │   └── web.xml
        ├── css/            # Modular responsive stylesheets
        ├── js/             # Storefront scripts (carousel & category scroller)
        └── images/         # Banners, categories, brands, and product assets
```

---

## Local Setup & Running

### 1. Prerequisites
- **JDK 21**
- **Apache Maven 3.9+**
- **MySQL 8.0+** (database name: `shopfusion`)
- **Apache Tomcat 10.1.x**

### 2. Configure Credentials
Copy the example configuration files in `src/main/resources/` (all secret files are git-ignored) or set the corresponding environment variables:

1. **Database** (`src/main/resources/db.properties` or env vars `SF_DB_URL`, `SF_DB_USER`, `SF_DB_PASSWORD`):
   ```properties
   db.url=jdbc:mysql://localhost:3306/shopfusion?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   db.user=root
   db.password=YOUR_MYSQL_PASSWORD
   ```

2. **Razorpay** (`src/main/resources/payment.properties` or env vars `RAZORPAY_KEY_ID`, `RAZORPAY_KEY_SECRET`, `RAZORPAY_WEBHOOK_SECRET`):
   ```properties
   razorpay.key.id=YOUR_RAZORPAY_KEY_ID
   razorpay.key.secret=YOUR_RAZORPAY_KEY_SECRET
   ```

3. **Google Sign-In (Optional)** (`src/main/resources/google.properties` or env vars `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`):
   - When configured, **Sign in with Google** uses live Google OAuth 2.0.
   - When omitted, ShopFusion uses its built-in interactive Google Account Chooser flow for local testing.

### 3. Build & Deploy
```bash
mvn clean package
```
Deploy the generated `target/shopfusion-1.0-SNAPSHOT.war` (or exploded folder `target/shopfusion-1.0-SNAPSHOT`) to **Apache Tomcat 10.1.x** (e.g., context path `/shopfusion`), then open:
```text
http://localhost:8080/shopfusion/
```

---

## Author
- **Dinesh Karri** — [GitHub Profile](https://github.com/Dinesh-Karri)
