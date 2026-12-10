package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateEmployeeCodeException extends BusinessException {

    public DuplicateEmployeeCodeException(String employeeCode) {
        super("Another cashier already has the employee bankCode '" + employeeCode + "'");
    }
}
