package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that an inventory cannot be deleted while it still contains items.
 */
public class InventoryNotEmptyException extends BusinessException {
    // Initializes this exception with the supplied business error message.
    public InventoryNotEmptyException(String message) {
        super(message);
    }
}
