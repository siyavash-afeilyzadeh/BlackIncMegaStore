package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class InventoryNotEmptyException extends BusinessException {
    public InventoryNotEmptyException(String message) {
        super(message);
    }
}
