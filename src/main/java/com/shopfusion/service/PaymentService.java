package com.shopfusion.service;

/**
 * Service managing payment order creation and gateway verification.
 */
public interface PaymentService {

    /**
     * Creates a payment order for a payable local order.
     * Enforces ownership, payability, and idempotency.
     *
     * @param userId  Authenticated customer ID
     * @param orderId Local order ID
     * @return PaymentOrderResult containing Razorpay Order ID and public credentials for Checkout JS
     */
    PaymentOrderResult createPaymentOrder(Long userId, Long orderId);

    /**
     * Verifies the cryptographic HMAC-SHA256 signature returned by Razorpay Checkout
     * and performs an atomic transaction to transition payments, attempts, and order status.
     *
     * @param userId            Authenticated customer ID
     * @param orderId           Local order ID
     * @param razorpayOrderId   Razorpay order ID (e.g. order_...)
     * @param razorpayPaymentId Razorpay payment ID (e.g. pay_...)
     * @param razorpaySignature Cryptographic HMAC-SHA256 signature
     * @param paymentMethod     Payment method used (e.g. upi, card, netbanking)
     * @return PaymentVerificationResult outcome
     */
    PaymentVerificationResult verifyPayment(Long userId, Long orderId,
                                            String razorpayOrderId,
                                            String razorpayPaymentId,
                                            String razorpaySignature,
                                            String paymentMethod);
}
