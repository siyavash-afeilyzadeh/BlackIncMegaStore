package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class InvalidQuantityException extends BusinessException {
    public InvalidQuantityException(String message) {
        super(message);
    }
}
