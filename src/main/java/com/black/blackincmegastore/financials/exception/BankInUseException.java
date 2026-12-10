package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class BankInUseException extends BusinessException {

    public BankInUseException(Long bankId) {
        super("Bank " + bankId + " still has bank accounts and cannot be deleted");
    }
}
