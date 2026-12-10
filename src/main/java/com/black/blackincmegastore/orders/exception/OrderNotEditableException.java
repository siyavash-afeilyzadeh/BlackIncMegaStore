package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when an order cannot be edited in its current state.
 */

public class OrderNotEditableException extends BusinessException {
    // Creates an exception for an order that cannot be edited.
    public OrderNotEditableException(String message) {
        super("order number "+ message +"is not editable");
    }
}
