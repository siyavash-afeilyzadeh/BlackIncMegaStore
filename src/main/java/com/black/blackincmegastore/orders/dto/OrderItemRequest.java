package com.black.blackincmegastore.orders.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
/**
 * Carries a product identifier and quantity for an order line.
 */

public record OrderItemRequest(
        @NotNull @Positive Long productId, // Product identifier.
        @NotNull @Positive Integer quantity // Positive number of product units.
) {
}
