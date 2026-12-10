package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class InactiveProductException extends BusinessException {
    public InactiveProductException(String message) {
        super(message);
    }
}