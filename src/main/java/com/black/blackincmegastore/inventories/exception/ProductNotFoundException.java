package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that the requested product does not exist.
 */
public class ProductNotFoundException extends BusinessException {
    // Initializes this exception with the supplied business error message.
    public ProductNotFoundException(String message) {
        super(message);
    }
}
