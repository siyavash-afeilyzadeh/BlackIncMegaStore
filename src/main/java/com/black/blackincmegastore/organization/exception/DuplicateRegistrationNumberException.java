package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when an organization registration number is already in use.
 */

public class DuplicateRegistrationNumberException extends BusinessException {

    // Creates an exception for a duplicate registration number.
    public DuplicateRegistrationNumberException(String registrationNumber) {
        super("An organization with registration number '" + registrationNumber + "' already exists");
    }
}
