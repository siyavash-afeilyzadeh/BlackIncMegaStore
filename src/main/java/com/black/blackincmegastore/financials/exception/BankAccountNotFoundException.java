package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a requested bank account does not exist.
 */

public class BankAccountNotFoundException extends BusinessException {

    // Performs the bank account not found exception operation.
    public BankAccountNotFoundException(Long bankAccountId) {
        super("Bank account " + bankAccountId + " not found");
    }
}
