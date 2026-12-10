package com.black.blackincmegastore.products.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.products.dto.ProductCategoryDto;
import com.black.blackincmegastore.products.dto.ProductCategoryRequest;

import java.util.List;
/**
 * Defines business operations for product categories.
 */


public interface ProductCategoryService extends BaseService<ProductCategoryRequest, ProductCategoryDto> {
    // Returns the direct child categories of the specified parent.
    List<ProductCategoryDto> findSubCategories(Long parentId);
}
