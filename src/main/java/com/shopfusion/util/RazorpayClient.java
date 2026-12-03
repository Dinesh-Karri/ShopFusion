package com.shopfusion.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lightweight, zero-dependency client for Razorpay Payments.
 *
 * Utilizes native Java 21 java.net.http.HttpClient and javax.crypto.Mac.
 *
 * SECURITY POLICY:
 * - Credentials, authorization headers, and raw payment signatures are NEVER logged.
 * - Key Secret is loaded on-demand and kept strictly in memory during HMAC execution.
 * - Signatures are compared using constant-time MessageDigest.isEqual() to prevent timing attacks.
 */
public class RazorpayClient {

    private static final String ORDERS_API_URL = "https://api.razorpay.com/v1/orders";
    private static final String PAYMENTS_API_URL = "https://api.razorpay.com/v1/payments";
    private static final String HMAC_SHA256 = "HmacSHA256";

    private final HttpClient httpClient;

    public RazorpayClient() {
        this(HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build());
    }

    public RazorpayClient(HttpClient httpClient) {
        this.httpClient = httpClient != null ? httpClient : HttpClient.newHttpClient();
    }

    /**
     * Creates an order with Razorpay Orders API.
     *
     * @param inrAmount Order amount in Indian Rupees (e.g. 5198.00)
     * @param receipt   Local order number for correlation (e.g. SF-1790871222570-9359)
     * @return RazorpayOrderResponse containing Razorpay order ID and details
     */
    public RazorpayOrderResponse createOrder(BigDecimal inrAmount, String receipt) {
        if (inrAmount == null || inrAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Order amount must be greater than zero.");
        }
        if (receipt == null || receipt.isBlank()) {
            throw new IllegalArgumentException("Receipt order reference is required.");
        }

        // Convert INR BigDecimal to paise (1 INR = 100 paise)
        long amountInPaise = inrAmount.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.UNNECESSARY)
                .longValueExact();

        String keyId = PaymentConfig.getKeyId();
        String keySecret = PaymentConfig.getKeySecret();

        String requestBody = String.format(
                "{\"amount\":%d,\"currency\":\"INR\",\"receipt\":\"%s\"}",
                amountInPaise,
                escapeJson(receipt.trim())
        );

        String credentials = keyId + ":" + keySecret;
        String authHeader = "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ORDERS_API_URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", authHeader)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            String responseBody = response.body();

            if (statusCode >= 200 && statusCode < 300) {
                return parseOrderResponse(responseBody);
            } else {
                String errorDescription = parseErrorDescription(responseBody);
                String errorCode = parseErrorCode(responseBody);
                throw new RazorpayApiException(
                        statusCode,
                        errorCode,
                        errorDescription != null ? errorDescription : "Razorpay order creation failed (HTTP " + statusCode + ")."
                );
            }

        } catch (RazorpayApiException e) {
            throw e;
        } catch (Exception e) {
            throw new RazorpayApiException("Network error during Razorpay order creation: " + e.getMessage(), e);
        }
    }

    /**
     * Verifies the cryptographic HMAC-SHA256 signature returned by Razorpay Checkout.
     * Uses the configured backend Key Secret.
     *
     * @param orderId           Razorpay Order ID (e.g. order_M0abcdef12345)
     * @param paymentId         Razorpay Payment ID (e.g. pay_M0abcdef12345)
     * @param receivedSignature Cryptographic signature submitted by the client
     * @return true if signature is valid; false otherwise
     */
    public boolean verifySignature(String orderId, String paymentId, String receivedSignature) {
        String keySecret = PaymentConfig.getKeySecret();
        return verifySignature(orderId, paymentId, receivedSignature, keySecret);
    }

    /**
     * Constant-time HMAC-SHA256 signature verification.
     *
     * Formula: HMAC_SHA256(orderId + "|" + paymentId, secret)
     */
    public static boolean verifySignature(String orderId, String paymentId, String receivedSignature, String keySecret) {
        if (orderId == null || orderId.isBlank()
                || paymentId == null || paymentId.isBlank()
                || receivedSignature == null || receivedSignature.isBlank()
                || keySecret == null || keySecret.isBlank()) {
            return false;
        }

        try {
            String payload = orderId.trim() + "|" + paymentId.trim();

            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKey = new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKey);

            byte[] expectedBytes = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expectedHex = bytesToHex(expectedBytes);

            byte[] expectedHexBytes = expectedHex.getBytes(StandardCharsets.UTF_8);
            byte[] receivedHexBytes = receivedSignature.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);

            // Constant-time comparison to prevent timing attacks
            return MessageDigest.isEqual(expectedHexBytes, receivedHexBytes);

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Minimal, zero-dependency JSON response parser for Razorpay order creation.
     */
    public static RazorpayOrderResponse parseOrderResponse(String json) {
        if (json == null || json.isBlank()) {
            throw new RazorpayApiException("Received empty response from Razorpay.");
        }

        String id = extractStringField(json, "id");
        Long amount = extractLongField(json, "amount");
        String currency = extractStringField(json, "currency");
        String receipt = extractStringField(json, "receipt");
        String status = extractStringField(json, "status");

        if (id == null || id.isBlank() || amount == null) {
            throw new RazorpayApiException("Malformed order response from Razorpay.");
        }

        return new RazorpayOrderResponse(
                id,
                amount,
                currency != null ? currency : "INR",
                receipt,
                status != null ? status : "created"
        );
    }

    private static String extractStringField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private static Long extractLongField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*([0-9]+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            try {
                return Long.parseLong(matcher.group(1));
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private static String parseErrorDescription(String json) {
        if (json == null) return null;
        Pattern pattern = Pattern.compile("\"description\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private static String parseErrorCode(String json) {
        if (json == null) return null;
        Pattern pattern = Pattern.compile("\"code\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Fetches a payment record directly from Razorpay's server using the Payments API.
     *
     * GET https://api.razorpay.com/v1/payments/{payment_id}
     *
     * Authentication: HTTP Basic Auth (RAZORPAY_KEY_ID : RAZORPAY_KEY_SECRET)
     *
     * SECURITY:
     * - Authorization header is NEVER logged.
     * - Full raw response body is NEVER logged.
     * - Only safe verification-relevant fields are extracted and returned.
     *
     * @param razorpayPaymentId Razorpay Payment ID (e.g. pay_M0abcdef12345)
     * @return RazorpayPaymentResponse containing gateway-authoritative payment status
     * @throws RazorpayApiException if the payment cannot be fetched or response is malformed
     */
    public RazorpayPaymentResponse fetchPayment(String razorpayPaymentId) {
        if (razorpayPaymentId == null || razorpayPaymentId.isBlank()) {
            throw new IllegalArgumentException("Razorpay Payment ID is required for payment fetch.");
        }

        String keyId = PaymentConfig.getKeyId();
        String keySecret = PaymentConfig.getKeySecret();

        String credentials = keyId + ":" + keySecret;
        String authHeader = "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        String url = PAYMENTS_API_URL + "/" + razorpayPaymentId.trim();

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .header("Authorization", authHeader)
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            String responseBody = response.body();

            if (statusCode >= 200 && statusCode < 300) {
                return parsePaymentResponse(responseBody);
            } else if (statusCode == 404) {
                throw new RazorpayApiException(statusCode, "NOT_FOUND",
                        "Payment not found on Razorpay gateway.");
            } else {
                String errorDescription = parseErrorDescription(responseBody);
                throw new RazorpayApiException(
                        statusCode,
                        parseErrorCode(responseBody),
                        errorDescription != null ? errorDescription : "Razorpay payment fetch failed (HTTP " + statusCode + ")."
                );
            }

        } catch (RazorpayApiException e) {
            throw e;
        } catch (Exception e) {
            throw new RazorpayApiException("Network error during Razorpay payment fetch: " + e.getMessage(), e);
        }
    }

    /**
     * Parses Razorpay payment fetch JSON response into RazorpayPaymentResponse.
     *
     * Expected fields from Razorpay API:
     * - id       : String  (payment ID)
     * - order_id : String  (associated order ID)
     * - status   : String  (captured, authorized, failed, etc.)
     * - amount   : Long    (amount in paise)
     * - currency : String  (e.g. INR)
     * - captured : Boolean (true if captured)
     * - method   : String  (upi, card, netbanking, wallet)
     */
    public static RazorpayPaymentResponse parsePaymentResponse(String json) {
        if (json == null || json.isBlank()) {
            throw new RazorpayApiException("Received empty payment response from Razorpay.");
        }

        String id = extractStringField(json, "id");
        String orderId = extractStringField(json, "order_id");
        String status = extractStringField(json, "status");
        Long amount = extractLongField(json, "amount");
        String currency = extractStringField(json, "currency");
        Boolean captured = extractBooleanField(json, "captured");
        String method = extractStringField(json, "method");

        if (id == null || id.isBlank()) {
            throw new RazorpayApiException("Malformed payment response: missing payment ID.");
        }

        return new RazorpayPaymentResponse(
                id,
                orderId,
                status != null ? status : "unknown",
                amount != null ? amount : 0L,
                currency != null ? currency : "INR",
                captured != null && captured,
                method
        );
    }

    /**
     * Extracts a boolean field from a JSON string using regex.
     */
    private static Boolean extractBooleanField(String json, String fieldName) {
        Pattern pattern = Pattern.compile("\"" + fieldName + "\"\\s*:\\s*(true|false)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Boolean.parseBoolean(matcher.group(1));
        }
        return null;
    }

    /**
     * Verifies the HMAC-SHA256 signature of a Razorpay webhook request body.
     *
     * Razorpay webhooks use a SEPARATE webhook secret (NOT the checkout key secret).
     * The signature is computed over the RAW request body bytes.
     *
     * Algorithm: HMAC_SHA256(rawBody, webhookSecret) -> hex -> compare with X-Razorpay-Signature header
     *
     * @param rawBody           The raw, unparsed HTTP request body
     * @param receivedSignature The X-Razorpay-Signature header value
     * @param webhookSecret     The webhook secret from Razorpay Dashboard
     * @return true if signature is valid; false otherwise
     */
    public static boolean verifyWebhookSignature(String rawBody, String receivedSignature, String webhookSecret) {
        if (rawBody == null || rawBody.isEmpty()
                || receivedSignature == null || receivedSignature.isBlank()
                || webhookSecret == null || webhookSecret.isBlank()) {
            return false;
        }

        try {
            Mac mac = Mac.getInstance(HMAC_SHA256);
            SecretKeySpec secretKey = new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), HMAC_SHA256);
            mac.init(secretKey);

            byte[] expectedBytes = mac.doFinal(rawBody.getBytes(StandardCharsets.UTF_8));
            String expectedHex = bytesToHex(expectedBytes);

            byte[] expectedHexBytes = expectedHex.getBytes(StandardCharsets.UTF_8);
            byte[] receivedHexBytes = receivedSignature.trim().toLowerCase(Locale.ROOT).getBytes(StandardCharsets.UTF_8);

            // Constant-time comparison to prevent timing attacks
            return MessageDigest.isEqual(expectedHexBytes, receivedHexBytes);

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Initiates a refund for a captured payment via Razorpay Refunds API.
     *
     * POST https://api.razorpay.com/v1/payments/{payment_id}/refund
     *
     * @param razorpayPaymentId Razorpay payment ID (e.g. pay_...)
     * @param inrAmount         Amount in INR to refund (must be > 0)
     * @param reason            Optional refund reason or note
     * @return RazorpayRefundResponse with refund status
     * @throws RazorpayApiException on API or network errors
     */
    public RazorpayRefundResponse refundPayment(String razorpayPaymentId, BigDecimal inrAmount, String reason) {
        if (razorpayPaymentId == null || razorpayPaymentId.isBlank()) {
            throw new IllegalArgumentException("Payment ID is required for refund.");
        }
        if (inrAmount == null || inrAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund amount must be greater than zero.");
        }

        long amountInPaise = inrAmount.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.UNNECESSARY)
                .longValueExact();

        String keyId = PaymentConfig.getKeyId();
        String keySecret = PaymentConfig.getKeySecret();

        String credentials = keyId + ":" + keySecret;
        String authHeader = "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));

        String url = PAYMENTS_API_URL + "/" + razorpayPaymentId.trim() + "/refund";

        String notesJson = (reason != null && !reason.isBlank())
                ? String.format(",\"notes\":{\"reason\":\"%s\"}", escapeJson(reason.trim()))
                : "";
        String requestBody = String.format("{\"amount\":%d%s}", amountInPaise, notesJson);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .header("Authorization", authHeader)
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            int statusCode = response.statusCode();
            String responseBody = response.body();

            if (statusCode >= 200 && statusCode < 300) {
                return parseRefundResponse(responseBody);
            } else {
                String errorDescription = parseErrorDescription(responseBody);
                String errorCode = parseErrorCode(responseBody);
                throw new RazorpayApiException(
                        statusCode,
                        errorCode,
                        errorDescription != null ? errorDescription : "Razorpay refund failed (HTTP " + statusCode + ")."
                );
            }
        } catch (RazorpayApiException e) {
            throw e;
        } catch (Exception e) {
            throw new RazorpayApiException("Network error during Razorpay refund: " + e.getMessage(), e);
        }
    }

    /**
     * Parses Razorpay refund JSON response into RazorpayRefundResponse.
     */
    public static RazorpayRefundResponse parseRefundResponse(String json) {
        if (json == null || json.isBlank()) {
            throw new RazorpayApiException("Received empty refund response from Razorpay.");
        }

        String id = extractStringField(json, "id");
        String paymentId = extractStringField(json, "payment_id");
        Long amount = extractLongField(json, "amount");
        String currency = extractStringField(json, "currency");
        String status = extractStringField(json, "status");

        if (id == null || id.isBlank()) {
            throw new RazorpayApiException("Malformed refund response: missing refund ID.");
        }

        return new RazorpayRefundResponse(
                id,
                paymentId,
                amount != null ? amount : 0L,
                currency != null ? currency : "INR",
                status != null ? status : "pending"
        );
    }
}
