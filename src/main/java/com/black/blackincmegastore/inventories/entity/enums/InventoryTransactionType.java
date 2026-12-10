package com.black.blackincmegastore.inventories.entity.enums;

/**
 * Defines how a transaction changes an inventory item quantity.
 */
public enum InventoryTransactionType {
    IN, // Adds the specified quantity to stock.
    OUT, // Removes the specified quantity from stock.
    RETURN, // Adds returned units back to stock.
    ADJUSTMENT // Applies a signed correction to the current quantity.
}
