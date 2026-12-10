package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateProductNameException extends BusinessException {
  public DuplicateProductNameException(String product) {
    super("this product : ("+ product + ") already exists");
  }
}
