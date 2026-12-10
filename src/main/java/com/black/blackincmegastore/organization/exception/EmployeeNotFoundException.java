package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class EmployeeNotFoundException extends BusinessException {

    public EmployeeNotFoundException(Long userId) {
        super("User " + userId + " does not exist");
    }
}
