package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

import java.math.BigDecimal;

/**
 * Signals that an account balance cannot cover a withdrawal.
 */

public class InsufficientBalanceException extends BusinessException {

    // Performs the insufficient balance exception operation.
    public InsufficientBalanceException(BigDecimal balance, BigDecimal amount) {
        super("Balance " + balance + " is not enough to withdraw " + amount);
    }
}
