package com.black.blackincmegastore.orders.entity.enums;
/**
 * Defines the business lifecycle states of an order.
 */

public enum OrderStatus {
    NEW, // The order is created and awaiting confirmation or changes.
    CONFIRMED, // The order is confirmed for processing.
    CANCELLED // The order has been cancelled.
}
