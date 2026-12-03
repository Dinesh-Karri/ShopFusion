package com.shopfusion.util;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Central State Machine Validator for ShopFusion Order Transitions.
 *
 * CONCEPTUAL ORDER LIFECYCLE:
 *   PLACED  ──►  CONFIRMED  ──►  PROCESSING  ──►  SHIPPED  ──►  DELIVERED
 *     │              │
 *     ▼              ▼
 *  CANCELLED      CANCELLED (with Refund)
 *
 * RULES:
 * 1. Forward progression is strictly sequential:
 *    PLACED -> CONFIRMED -> PROCESSING -> SHIPPED -> DELIVERED
 * 2. Cancellation is allowed ONLY from early states:
 *    - PLACED (unpaid: inventory release)
 *    - CONFIRMED (paid: inventory release + refund initiation)
 * 3. Terminal states cannot transition to anything:
 *    - DELIVERED is terminal (customer must use Return workflow)
 *    - CANCELLED is terminal
 * 4. In-transit orders (SHIPPED) cannot be cancelled (must be received then returned).
 * 5. Backwards transitions (e.g. DELIVERED -> PROCESSING, SHIPPED -> PLACED) are illegal.
 */
public final class OrderStatusTransition {

    public static final String STATUS_PLACED = "PLACED";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_PROCESSING = "PROCESSING";
    public static final String STATUS_SHIPPED = "SHIPPED";
    public static final String STATUS_DELIVERED = "DELIVERED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public static final String PAYMENT_PENDING = "PENDING";
    public static final String PAYMENT_PAID = "PAID";
    public static final String PAYMENT_FAILED = "FAILED";
    public static final String PAYMENT_REFUNDED = "REFUNDED";

    // Valid forward and cancellation transitions from each state
    private static final Map<String, Set<String>> VALID_TRANSITIONS;

    static {
        Map<String, Set<String>> map = new HashMap<>();

        // PLACED can transition to CONFIRMED (payment success) or CANCELLED (unpaid cancel)
        map.put(STATUS_PLACED, Set.of(STATUS_CONFIRMED, STATUS_CANCELLED));

        // CONFIRMED can transition to PROCESSING (warehouse picking) or CANCELLED (pre-shipment cancel with refund)
        map.put(STATUS_CONFIRMED, Set.of(STATUS_PROCESSING, STATUS_CANCELLED));

        // PROCESSING can transition to SHIPPED
        map.put(STATUS_PROCESSING, Set.of(STATUS_SHIPPED));

        // SHIPPED can transition to DELIVERED
        map.put(STATUS_SHIPPED, Set.of(STATUS_DELIVERED));

        // DELIVERED is terminal
        map.put(STATUS_DELIVERED, Collections.emptySet());

        // CANCELLED is terminal
        map.put(STATUS_CANCELLED, Collections.emptySet());

        VALID_TRANSITIONS = Collections.unmodifiableMap(map);
    }

    private OrderStatusTransition() {
        // Prevent instantiation
    }

    /**
     * Checks if a transition from currentStatus to targetStatus is legally permitted.
     *
     * @param currentStatus Current order status (e.g. PLACED, CONFIRMED)
     * @param targetStatus  Target order status (e.g. CONFIRMED, CANCELLED)
     * @return true if the transition is valid; false otherwise
     */
    public static boolean isValidTransition(String currentStatus, String targetStatus) {
        if (currentStatus == null || targetStatus == null) {
            return false;
        }

        String current = currentStatus.trim().toUpperCase();
        String target = targetStatus.trim().toUpperCase();

        // Idempotent self-transition is not a state change, but allowed as no-op check
        if (current.equals(target)) {
            return true;
        }

        Set<String> allowedTargets = VALID_TRANSITIONS.get(current);
        if (allowedTargets == null) {
            return false;
        }

        return allowedTargets.contains(target);
    }

    /**
     * Checks whether an order in the given status is eligible for cancellation by the customer.
     *
     * Permitted cancellation states:
     * - PLACED (unpaid, pre-payment)
     * - CONFIRMED (paid, pre-fulfillment)
     *
     * @param status Current order status
     * @return true if cancellable; false if in-transit, delivered, or already cancelled
     */
    public static boolean isCancellable(String status) {
        if (status == null) {
            return false;
        }
        String clean = status.trim().toUpperCase();
        return STATUS_PLACED.equals(clean) || STATUS_CONFIRMED.equals(clean);
    }

    /**
     * Checks whether an order is in a terminal state (cannot undergo further transitions).
     */
    public static boolean isTerminal(String status) {
        if (status == null) {
            return false;
        }
        String clean = status.trim().toUpperCase();
        return STATUS_DELIVERED.equals(clean) || STATUS_CANCELLED.equals(clean);
    }
}
