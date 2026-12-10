package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a bank cannot be deleted while it has accounts.
 */

public class BankInUseException extends BusinessException {

    // Performs the bank in use exception operation.
    public BankInUseException(Long bankId) {
        super("Bank " + bankId + " still has bank accounts and cannot be deleted");
    }
}
