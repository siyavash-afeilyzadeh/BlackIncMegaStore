package com.black.blackincmegastore.orders.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class OrderNotEditableException extends BusinessException {
    public OrderNotEditableException(String message) {
        super("order number "+ message +"is not editable");
    }
}
