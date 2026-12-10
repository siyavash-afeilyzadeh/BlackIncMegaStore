package com.black.blackincmegastore.orders.entity.enums;
/**
 * Defines the fulfillment state of an order shipment.
 */

public enum ShippingStatus {
    PENDING, // Shipping has not started.
    SHIPPED, // The order has been dispatched.
    DELIVERED, // The order has been delivered or collected.
    CANCELLED // Shipping was cancelled with the order.
}
