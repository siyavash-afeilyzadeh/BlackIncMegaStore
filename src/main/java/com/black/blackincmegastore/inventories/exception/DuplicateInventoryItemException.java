package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a product already has a stock entry in the selected inventory.
 */
public class DuplicateInventoryItemException extends BusinessException {
    // Initializes this exception with the supplied business error message.
    public DuplicateInventoryItemException(String message) {
        super(message);
    }
}
