package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class InventoryNotFoundException extends BusinessException {
    public InventoryNotFoundException(String message) {
        super(message);
    }
}
