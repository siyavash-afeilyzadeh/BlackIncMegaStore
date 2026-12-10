package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class CashierNotFoundException extends BusinessException {

    public CashierNotFoundException(Long cashierId) {
        super("Cashier " + cashierId + " not found");
    }
}
