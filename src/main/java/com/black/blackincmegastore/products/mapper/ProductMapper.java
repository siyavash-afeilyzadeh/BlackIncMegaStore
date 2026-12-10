package com.black.blackincmegastore.products.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.products.dto.ProductDto;
import com.black.blackincmegastore.products.dto.ProductRequest;
import com.black.blackincmegastore.products.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


@Mapper(config = MapStructConfig.class)
public interface ProductMapper extends BaseMapper<Product,ProductDto, ProductRequest> {
    @Mapping(target = "categoryId", source = "productCategory.id")
    @Mapping(target = "categoryTitle", source = "productCategory.title")
    ProductDto toDto(Product entity);

    @Mapping(target = "productCategory", ignore = true)
    @Mapping(target = "isActive", source = "active")
    Product toEntity(ProductRequest request);

    @Mapping(target = "productCategory", ignore = true)
    @Mapping(target = "isActive", source = "active")
    void updateEntity(ProductRequest request, @MappingTarget Product entity);

}
