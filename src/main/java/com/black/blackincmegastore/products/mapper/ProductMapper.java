package com.black.blackincmegastore.products.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.products.dto.ProductDto;
import com.black.blackincmegastore.products.dto.ProductRequest;
import com.black.blackincmegastore.products.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
/**
 * Maps product entities and requests to response DTOs.
 */


@Mapper(config = MapStructConfig.class)
public interface ProductMapper extends BaseMapper<Product,ProductDto, ProductRequest> {
    @Mapping(target = "categoryId", source = "productCategory.id")
    @Mapping(target = "categoryTitle", source = "productCategory.title")
    // Maps an entity to its response DTO.
    ProductDto toDto(Product entity);

    @Mapping(target = "productCategory", ignore = true)
    @Mapping(target = "isActive", source = "active")
    // Maps a request to a new entity.
    Product toEntity(ProductRequest request);

    @Mapping(target = "productCategory", ignore = true)
    @Mapping(target = "isActive", source = "active")
    // Applies editable request values to the existing entity.
    void updateEntity(ProductRequest request, @MappingTarget Product entity);

}
