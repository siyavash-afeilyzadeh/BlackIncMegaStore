package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when the same product appears more than once in an order.
 */

public class DuplicateOrderItemException extends BusinessException {
    // Creates an exception for a repeated product in an order.
    public DuplicateOrderItemException(String message) {
        super(message);
    }
}
