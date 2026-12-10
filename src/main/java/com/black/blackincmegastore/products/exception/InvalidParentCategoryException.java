package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a category parent would create an invalid hierarchy.
 */

public class InvalidParentCategoryException extends BusinessException {
    // Creates an exception for an invalid parent category.
    public InvalidParentCategoryException(String parentCategory) {
        super("Invalid ParentCategory"+ parentCategory);
    }
}
