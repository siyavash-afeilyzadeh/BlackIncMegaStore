package com.black.blackincmegastore.delivery.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Indicates that a requested delivery status change is not allowed from its
 * current state.
 */
public class InvalidDeliveryStatusTransitionException extends BusinessException {

    /** Creates an error describing why the requested transition is invalid. */
    // Creates an exception for an invalid delivery status transition.
    public InvalidDeliveryStatusTransitionException(String message) {
        super(message);
    }
}
