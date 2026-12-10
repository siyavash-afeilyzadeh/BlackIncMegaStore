package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a stock movement would reduce the available quantity below zero.
 */
public class InsufficientStockException extends BusinessException {
    // Initializes this exception with the supplied business error message.
    public InsufficientStockException(String message) {
        super(message);
    }
}
