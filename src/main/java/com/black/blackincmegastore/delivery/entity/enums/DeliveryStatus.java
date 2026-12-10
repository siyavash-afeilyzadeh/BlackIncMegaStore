package com.black.blackincmegastore.delivery.entity.enums;

/**
 * Defines the possible statuses of a delivery.
 */
public enum DeliveryStatus {

    PREPARING,  // Delivery is being prepared
    SENT,       // Delivery has been dispatched
    DELIVERED,  // Delivery has been completed
    FAILED,     // Delivery attempt has failed
    CANCELLED   // Delivery has been cancelled
}
