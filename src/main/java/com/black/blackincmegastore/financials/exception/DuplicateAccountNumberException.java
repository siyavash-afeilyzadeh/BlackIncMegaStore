package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateAccountNumberException extends BusinessException {

    public DuplicateAccountNumberException(String accountNumber) {
        super("Another bank account already has the number '" + accountNumber + "'");
    }
}
