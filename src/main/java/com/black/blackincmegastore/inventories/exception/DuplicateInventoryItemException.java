package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateInventoryItemException extends BusinessException {
    public DuplicateInventoryItemException(String message) {
        super(message);
    }
}
