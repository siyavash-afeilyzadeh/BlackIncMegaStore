package com.black.blackincmegastore.delivery.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/** Indicates that a courier email address is already assigned to another courier. */
public class DuplicateCourierEmailException extends BusinessException {
    /**
     * Creates a conflict error for an email address already in use.
     *
     * @param message duplicate email address
     */
    // Creates an exception for a duplicate courier email.
    public DuplicateCourierEmailException(String message) {
        super("Email " + message + " is already taken");
    }
}
