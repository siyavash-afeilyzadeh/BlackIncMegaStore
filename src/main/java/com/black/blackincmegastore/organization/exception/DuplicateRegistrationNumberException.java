package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateRegistrationNumberException extends BusinessException {

    public DuplicateRegistrationNumberException(String registrationNumber) {
        super("An organization with registration number '" + registrationNumber + "' already exists");
    }
}
