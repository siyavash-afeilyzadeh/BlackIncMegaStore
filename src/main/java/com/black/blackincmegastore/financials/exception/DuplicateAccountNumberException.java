package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a bank account number is already in use.
 */

public class DuplicateAccountNumberException extends BusinessException {

    // Performs the duplicate account number exception operation.
    public DuplicateAccountNumberException(String accountNumber) {
        super("Another bank account already has the number '" + accountNumber + "'");
    }
}
