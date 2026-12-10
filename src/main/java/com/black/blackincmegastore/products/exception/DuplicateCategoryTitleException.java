package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a category title is already in use.
 */

public class DuplicateCategoryTitleException extends BusinessException {
    // Creates an exception for the duplicate category title.
    public DuplicateCategoryTitleException(String title) {
        super("this category : ("+ title + ") already exists");
    }
}
