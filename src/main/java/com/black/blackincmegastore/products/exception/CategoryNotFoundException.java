package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a requested product category does not exist.
 */

public class CategoryNotFoundException extends BusinessException {
  // Creates an exception for the missing category.
  public CategoryNotFoundException(String category) {
    super(category + "Not Found" );
  }
}
