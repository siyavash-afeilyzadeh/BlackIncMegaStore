package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that the requested inventory does not exist.
 */
public class InventoryNotFoundException extends BusinessException {
    // Initializes this exception with the supplied business error message.
    public InventoryNotFoundException(String message) {
        super(message);
    }
}
