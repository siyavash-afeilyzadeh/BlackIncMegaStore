package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a product referenced by an order does not exist.
 */

public class ProductNotFoundException extends BusinessException {
    // Creates an exception for a missing product.
    public ProductNotFoundException(String message) {
        super(message);
    }
}
