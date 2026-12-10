package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a requested cashier cashbox does not exist.
 */

public class CashierNotFoundException extends BusinessException {

    // Performs the cashier not found exception operation.
    public CashierNotFoundException(Long cashierId) {
        super("Cashier " + cashierId + " not found");
    }
}
