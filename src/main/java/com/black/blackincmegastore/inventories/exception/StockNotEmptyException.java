package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class StockNotEmptyException extends BusinessException {
    public StockNotEmptyException(String message) {
        super(message);
    }
}
