package com.black.blackincmegastore.products.dto;
/**
 * Exposes product category details to API clients.
 */

public record ProductCategoryDto(
        Long id, // Product or category identifier.
        String title, // Category title.
        String description, // Optional product or category description.
//        Boolean isActive,
        Boolean active, // Whether the category is active.
        Long parentId // Identifier of the parent category, if present.
) {
}
