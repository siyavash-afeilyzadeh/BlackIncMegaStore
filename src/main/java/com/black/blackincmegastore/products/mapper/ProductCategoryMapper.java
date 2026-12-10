package com.black.blackincmegastore.products.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.products.dto.ProductCategoryDto;
import com.black.blackincmegastore.products.dto.ProductCategoryRequest;
import com.black.blackincmegastore.products.entity.ProductCategory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
/**
 * Maps product category entities and requests to response DTOs.
 */

@Mapper(config = MapStructConfig.class)
public interface ProductCategoryMapper extends BaseMapper<ProductCategory,ProductCategoryDto, ProductCategoryRequest> {
    @Mapping(target = "parentId", source = "parentCategory.id")
    @Mapping(target = "active", source = "isActive")
    // Maps an entity to its response DTO.
    ProductCategoryDto toDto(ProductCategory entity);

    @Mapping(target = "parentCategory", ignore = true)
    // Maps a request to a new entity.
    ProductCategory toEntity(ProductCategoryRequest request);

    @Mapping(target = "parentCategory", ignore = true)
    // Updates an existing category while leaving its parent assignment to the service.
    void updateEntity(
            ProductCategoryRequest request,
            @MappingTarget ProductCategory entity);
}
