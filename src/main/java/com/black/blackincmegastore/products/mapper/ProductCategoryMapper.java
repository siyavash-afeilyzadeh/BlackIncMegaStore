package com.black.blackincmegastore.products.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.products.dto.ProductCategoryDto;
import com.black.blackincmegastore.products.dto.ProductCategoryRequest;
import com.black.blackincmegastore.products.entity.ProductCategory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapStructConfig.class)
public interface ProductCategoryMapper extends BaseMapper<ProductCategory,ProductCategoryDto, ProductCategoryRequest> {
    @Mapping(target = "parentId", source = "parentCategory.id")
    @Mapping(target = "active", source = "isActive")
    ProductCategoryDto toDto(ProductCategory entity);

    @Mapping(target = "parentCategory", ignore = true)
    ProductCategory toEntity(ProductCategoryRequest request);

    @Mapping(target = "parentCategory", ignore = true)
    void updateEntity(
            ProductCategoryRequest request,
            @MappingTarget ProductCategory entity);
}
