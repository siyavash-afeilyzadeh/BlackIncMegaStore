package com.black.blackincmegastore.products.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.products.dto.ProductCategoryDto;
import com.black.blackincmegastore.products.dto.ProductCategoryRequest;

import java.util.List;


public interface ProductCategoryService extends BaseService<ProductCategoryRequest, ProductCategoryDto> {
    List<ProductCategoryDto> findSubCategories(Long parentId);
}
