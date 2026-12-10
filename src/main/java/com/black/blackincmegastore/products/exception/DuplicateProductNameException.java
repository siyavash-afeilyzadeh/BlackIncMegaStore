package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a product name is already in use.
 */

public class DuplicateProductNameException extends BusinessException {
  // Creates an exception for the duplicate product name.
  public DuplicateProductNameException(String product) {
    super("this product : ("+ product + ") already exists");
  }
}
