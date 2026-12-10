package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a stock item cannot be deleted while its quantity is nonzero.
 */
public class StockNotEmptyException extends BusinessException {
    // Initializes this exception with the supplied business error message.
    public StockNotEmptyException(String message) {
        super(message);
    }
}
