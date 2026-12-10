package com.black.blackincmegastore.orders.entity.enums;
/**
 * Defines how an order is delivered or collected.
 */

public enum ShippingMethod {
    POST, // The order is shipped using postal delivery.
    PICKUP, // The customer collects the order in person.
    COURIER // The order is delivered by an assigned courier.
}
