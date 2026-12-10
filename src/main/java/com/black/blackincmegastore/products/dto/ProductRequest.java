package com.black.blackincmegastore.products.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
/**
 * Carries validated data for creating or updating a product.
 */

public record ProductRequest(
        @NotBlank @Size(max = 30) String name,
        @NotNull @Positive BigDecimal price, // Product price.
        @Size(max = 200) String description,
        Boolean active, // Whether the product is active.
        @NotNull @Positive Long categoryId // Identifier of the assigned category.
//        Boolean isActive,
//        Long productCategoryDto,
        ) {
}

