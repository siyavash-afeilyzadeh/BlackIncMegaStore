package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a requested bank does not exist.
 */

public class BankNotFoundException extends BusinessException {

    // Performs the bank not found exception operation.
    public BankNotFoundException(Long bankId) {
        super("Bank " + bankId + " not found");
    }
}
