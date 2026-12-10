package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateCategoryTitleException extends BusinessException {
    public DuplicateCategoryTitleException(String title) {
        super("this category : ("+ title + ") already exists");
    }
}
