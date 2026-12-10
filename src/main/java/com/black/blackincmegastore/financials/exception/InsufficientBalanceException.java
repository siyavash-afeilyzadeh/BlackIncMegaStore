package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

import java.math.BigDecimal;

public class InsufficientBalanceException extends BusinessException {

    public InsufficientBalanceException(BigDecimal balance, BigDecimal amount) {
        super("Balance " + balance + " is not enough to withdraw " + amount);
    }
}
