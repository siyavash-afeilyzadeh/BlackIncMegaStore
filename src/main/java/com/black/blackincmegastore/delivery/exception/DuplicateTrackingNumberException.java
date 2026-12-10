package com.black.blackincmegastore.delivery.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/** Indicates that an active delivery already uses the requested tracking number. */
public class DuplicateTrackingNumberException extends BusinessException {
    /**
     * Creates a conflict error for a tracking number already in use.
     *
     * @param message duplicate tracking number
     */
    // Creates an exception for a duplicate tracking number.
    public DuplicateTrackingNumberException(String message) {
        super("The tracking Number " + message + " is already taken");
    }
}
