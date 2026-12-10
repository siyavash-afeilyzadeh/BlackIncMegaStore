package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that an inventory name is already in use.
 */
public class DuplicateInventoryNameException extends BusinessException {
    // Initializes this exception with the supplied business error message.
    public DuplicateInventoryNameException(String message) {
        super(message);
    }
}
