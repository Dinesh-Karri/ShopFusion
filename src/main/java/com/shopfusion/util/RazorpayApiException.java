package com.shopfusion.util;

/**
 * Exception thrown when Razorpay API returns a non-2xx response or connection failure.
 *
 * SECURITY POLICY:
 * Does not expose Razorpay keys, secrets, or authorization headers in messages.
 */
public class RazorpayApiException extends RuntimeException {

    private final int statusCode;
    private final String errorCode;

    public RazorpayApiException(String message) {
        super(message);
        this.statusCode = 0;
        this.errorCode = null;
    }

    public RazorpayApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.errorCode = null;
    }

    public RazorpayApiException(int statusCode, String errorCode, String message) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
