package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a referenced employee does not exist.
 */

public class EmployeeNotFoundException extends BusinessException {

    // Creates an exception for the missing employee identifier.
    public EmployeeNotFoundException(Long userId) {
        super("User " + userId + " does not exist");
    }
}
