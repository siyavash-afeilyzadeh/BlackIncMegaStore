package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when an order references a product that is inactive.
 */

public class InactiveProductException extends BusinessException {
    // Creates an exception for an inactive product.
    public InactiveProductException(String message) {
        super(message);
    }
}
