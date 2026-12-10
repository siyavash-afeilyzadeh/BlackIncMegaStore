package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a branch already has a department with the requested code.
 */

public class DuplicateDepartmentCodeException extends BusinessException {

    // Creates an exception for a duplicate department code.
    public DuplicateDepartmentCodeException(String code) {
        super("This branch already has a department with code '" + code + "'");
    }
}
