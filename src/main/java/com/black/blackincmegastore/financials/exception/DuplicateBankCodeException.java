package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Signals that a bank code is already in use.
 */

public class DuplicateBankCodeException extends BusinessException {

    // Performs the duplicate bank code exception operation.
    public DuplicateBankCodeException(String code) {
        super("Another bank already uses the bankCode '" + code + "'");
    }
}
