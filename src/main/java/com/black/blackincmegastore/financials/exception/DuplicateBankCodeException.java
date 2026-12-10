package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateBankCodeException extends BusinessException {

    public DuplicateBankCodeException(String code) {
        super("Another bank already uses the bankCode '" + code + "'");
    }
}
