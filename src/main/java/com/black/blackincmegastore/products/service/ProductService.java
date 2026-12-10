package com.black.blackincmegastore.products.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.products.dto.ProductDto;
import com.black.blackincmegastore.products.dto.ProductRequest;

import java.util.List;


public interface ProductService extends BaseService<ProductRequest, ProductDto> {
    List<ProductDto> findByCategory(Long categoryId);
}
