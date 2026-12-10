package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class BankNotFoundException extends BusinessException {

    public BankNotFoundException(Long bankId) {
        super("Bank " + bankId + " not found");
    }
}
