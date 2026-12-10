package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class CategoryInUseException extends BusinessException {
  public CategoryInUseException(String message) {
    super(message);
  }
}
