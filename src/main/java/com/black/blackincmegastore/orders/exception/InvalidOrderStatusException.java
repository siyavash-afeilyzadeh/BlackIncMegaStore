package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when an order action is not allowed in its current state.
 */

public class InvalidOrderStatusException extends BusinessException {
    // Creates an exception for an invalid order status action.
    public InvalidOrderStatusException(String message) {
        super(message);
    }
}
