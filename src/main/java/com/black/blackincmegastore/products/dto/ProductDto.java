package com.black.blackincmegastore.products.dto;


import java.math.BigDecimal;
/**
 * Exposes product details to API clients.
 */

public record ProductDto(
        Long id, // Product or category identifier.
        String name, // Product name.
        BigDecimal price, // Product price.
        String description, // Optional product description.
        Boolean isActive, // Whether the product is active.
        Long categoryId, // Identifier of the assigned category.
        String categoryTitle // Title of the assigned category.
//        Long productCategoryId,
//        String productCategoryTitle,
//        ProductCategoryDto productCategoryDto
) {
}
