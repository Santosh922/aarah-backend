package com.aarah.backend.order.enums;

/**
 * Lifecycle status of an order.
 *
 * <p>Flow: PENDING → CONFIRMED → SHIPPED → DELIVERED. Terminal states include
 * CANCELLED and RETURNED.</p>
 */
public enum OrderStatus {

    /** Order placed; stock reserved. */
    PENDING,

    /** Payment confirmed / order accepted for fulfillment. */
    CONFIRMED,

    /** Order handed to carrier. */
    SHIPPED,

    /** Delivered to customer. */
    DELIVERED,

    /** Cancelled before completion. */
    CANCELLED,

    /** Return completed after delivery. */
    RETURNED
}
