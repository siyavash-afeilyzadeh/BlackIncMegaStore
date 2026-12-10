package com.black.blackincmegastore.inventories.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateInventoryNameException extends BusinessException {
    public DuplicateInventoryNameException(String message) {
        super(message);
    }
}
