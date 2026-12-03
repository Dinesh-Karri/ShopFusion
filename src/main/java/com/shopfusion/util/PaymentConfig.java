package com.shopfusion.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Secure configuration provider for Razorpay gateway credentials.
 *
 * SECURITY POLICY:
 * - Credentials must NEVER be committed to source code or logged.
 * - Key Secret is strictly backend-only and must NEVER be transmitted to the browser/JSP/JSON.
 * - Primary source: Environment Variables (RAZORPAY_KEY_ID, RAZORPAY_KEY_SECRET).
 * - Secondary source: Java System Properties (-Drazorpay.key.id, -Drazorpay.key.secret).
 * - Tertiary source: Optional local `payment.properties` on the classpath.
 */
public final class PaymentConfig {

    public static final String ENV_KEY_ID = "RAZORPAY_KEY_ID";
    public static final String ENV_KEY_SECRET = "RAZORPAY_KEY_SECRET";
    public static final String ENV_WEBHOOK_SECRET = "RAZORPAY_WEBHOOK_SECRET";

    public static final String PROP_KEY_ID = "razorpay.key.id";
    public static final String PROP_KEY_SECRET = "razorpay.key.secret";
    public static final String PROP_WEBHOOK_SECRET = "razorpay.webhook.secret";

    private static final String PROPERTIES_FILE = "payment.properties";

    private PaymentConfig() {
        // Prevent instantiation
    }

    /**
     * Resolves the Razorpay Key ID (public merchant identifier).
     *
     * @return Razorpay Key ID
     * @throws IllegalStateException if the Key ID has not been configured
     */
    public static String getKeyId() {
        String keyId = resolveProperty(ENV_KEY_ID, PROP_KEY_ID);
        if (keyId == null || keyId.isBlank() || keyId.startsWith("YOUR_")) {
            throw new IllegalStateException(
                    "Razorpay Key ID is not configured. Please set the RAZORPAY_KEY_ID environment variable."
            );
        }
        return keyId.trim();
    }

    /**
     * Resolves the Razorpay Key Secret.
     *
     * STRICT SECURITY WARNING:
     * This secret MUST only be accessed by backend cryptographic signature verification
     * or authorized server-to-server Razorpay API requests.
     * NEVER print, log, or serialize this value into HTTP responses, JSON, or JSP views.
     *
     * @return Razorpay Key Secret
     * @throws IllegalStateException if the Key Secret has not been configured
     */
    public static String getKeySecret() {
        String keySecret = resolveProperty(ENV_KEY_SECRET, PROP_KEY_SECRET);
        if (keySecret == null || keySecret.isBlank() || keySecret.startsWith("YOUR_")) {
            throw new IllegalStateException(
                    "Razorpay Key Secret is not configured. Please set the RAZORPAY_KEY_SECRET environment variable."
            );
        }
        return keySecret.trim();
    }

    /**
     * Checks whether both Razorpay Key ID and Key Secret are configured without throwing an exception.
     *
     * @return true if both credentials are present and not placeholders
     */
    public static boolean isConfigured() {
        try {
            String keyId = resolveProperty(ENV_KEY_ID, PROP_KEY_ID);
            String keySecret = resolveProperty(ENV_KEY_SECRET, PROP_KEY_SECRET);
            return keyId != null && !keyId.isBlank() && !keyId.startsWith("YOUR_")
                    && keySecret != null && !keySecret.isBlank() && !keySecret.startsWith("YOUR_");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Resolves the Razorpay Webhook Secret.
     *
     * IMPORTANT: This is a DIFFERENT credential from the Key Secret.
     * It is configured in the Razorpay Dashboard under Webhooks settings.
     *
     * SECURITY: This secret is used exclusively for server-to-server webhook
     * signature verification. NEVER log or expose it.
     *
     * @return Razorpay Webhook Secret
     * @throws IllegalStateException if the Webhook Secret has not been configured
     */
    public static String getWebhookSecret() {
        String webhookSecret = resolveProperty(ENV_WEBHOOK_SECRET, PROP_WEBHOOK_SECRET);
        if (webhookSecret == null || webhookSecret.isBlank() || webhookSecret.startsWith("YOUR_")) {
            throw new IllegalStateException(
                    "Razorpay Webhook Secret is not configured. Please set the RAZORPAY_WEBHOOK_SECRET environment variable."
            );
        }
        return webhookSecret.trim();
    }

    /**
     * Checks whether the Razorpay Webhook Secret is configured without throwing an exception.
     *
     * @return true if the webhook secret is present and not a placeholder
     */
    public static boolean isWebhookConfigured() {
        try {
            String webhookSecret = resolveProperty(ENV_WEBHOOK_SECRET, PROP_WEBHOOK_SECRET);
            return webhookSecret != null && !webhookSecret.isBlank() && !webhookSecret.startsWith("YOUR_");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Hierarchical resolution:
     * 1. Environment variable
     * 2. System property
     * 3. Local properties file from classpath
     */
    private static String resolveProperty(String envName, String propName) {
        // 1. Environment variable
        String value = System.getenv(envName);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }

        // 2. System property
        value = System.getProperty(propName);
        if (value != null && !value.isBlank()) {
            return value.trim();
        }

        // 3. Classpath properties file fallback
        Properties props = loadClasspathProperties();
        if (props != null) {
            value = props.getProperty(propName);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
            value = props.getProperty(envName);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
        }

        return null;
    }

    private static Properties loadClasspathProperties() {
        try (InputStream is = PaymentConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                return props;
            }
        } catch (IOException e) {
            // Silently ignore if properties file is not present or cannot be read
        }
        return null;
    }
}
