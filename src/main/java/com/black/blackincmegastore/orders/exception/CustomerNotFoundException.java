package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when the customer referenced by an order does not exist.
 */

public class CustomerNotFoundException extends BusinessException {
    // Creates an exception for a missing order customer.
    public CustomerNotFoundException(String message) {
        super(message);
    }
}
