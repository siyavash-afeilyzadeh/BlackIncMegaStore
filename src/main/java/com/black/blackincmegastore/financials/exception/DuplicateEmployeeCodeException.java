package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a cashier employee code is already in use.
 */

public class DuplicateEmployeeCodeException extends BusinessException {

    // Performs the duplicate employee code exception operation.
    public DuplicateEmployeeCodeException(String employeeCode) {
        super("Another cashier already has the employee bankCode '" + employeeCode + "'");
    }
}
