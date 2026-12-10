package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class InvalidParentCategoryException extends BusinessException {
    public InvalidParentCategoryException(String parentCategory) {
        super("Invalid ParentCategory"+ parentCategory);
    }
}
