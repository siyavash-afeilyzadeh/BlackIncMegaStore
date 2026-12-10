package com.black.blackincmegastore.inventories.entity.enums;

/**
 * Identifies the source associated with a stock transaction.
 */
public enum InventoryReferenceType {
    ORDER, // The transaction is linked to an order.
    MANUAL // The transaction was entered manually.
}
