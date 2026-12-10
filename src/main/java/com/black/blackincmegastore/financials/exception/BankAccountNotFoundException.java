package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class BankAccountNotFoundException extends BusinessException {

    public BankAccountNotFoundException(Long bankAccountId) {
        super("Bank account " + bankAccountId + " not found");
    }
}
