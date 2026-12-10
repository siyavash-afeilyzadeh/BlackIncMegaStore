
package com.black.blackincmegastore.products.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
/**
 * Carries validated data for creating or updating a product category.
 */

public record ProductCategoryRequest(

        @NotBlank @Size(max = 30) String title, // Category title.
        @Size(max = 200) String description, // Optional category description.
        Boolean isActive, // Whether the category is active.
        @Positive Long parentId // Identifier of the parent category, if present.
) {
}
