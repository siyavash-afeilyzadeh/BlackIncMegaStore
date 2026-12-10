package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a category cannot be deleted because it is in use.
 */

public class CategoryInUseException extends BusinessException {
  // Creates an exception for a category that is still in use.
  public CategoryInUseException(String message) {
    super(message);
  }
}
