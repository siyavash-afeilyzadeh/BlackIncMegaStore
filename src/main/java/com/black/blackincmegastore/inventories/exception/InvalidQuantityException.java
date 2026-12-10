package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a stock movement contains an invalid quantity.
 */
public class InvalidQuantityException extends BusinessException {
    // Initializes this exception with the supplied business error message.
    public InvalidQuantityException(String message) {
        super(message);
    }
}
