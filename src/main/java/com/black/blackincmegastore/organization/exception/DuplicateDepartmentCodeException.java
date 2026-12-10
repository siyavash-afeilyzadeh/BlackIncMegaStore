package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateDepartmentCodeException extends BusinessException {

    public DuplicateDepartmentCodeException(String code) {
        super("This branch already has a department with code '" + code + "'");
    }
}
