package com.black.blackincmegastore.products.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class CategoryNotFoundException extends BusinessException {
  public CategoryNotFoundException(String category) {
    super(category + "Not Found" );
  }
}
