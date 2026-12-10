package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateOrderItemException extends BusinessException {
    public DuplicateOrderItemException(String message) {
        super(message);
    }
}
