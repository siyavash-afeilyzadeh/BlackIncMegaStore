package com.black.blackincmegastore.inventories.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Carries inventory item details accepted when creating or updating a stock entry.
 */
public record InventoryItemRequest(
        @NotNull Long inventoryId, // The identifier of the associated inventory.
        @NotNull Long productId, // The identifier of the associated product.
        @NotNull Integer minimumQuantity, // The threshold below which this item is considered low in stock.
        @NotBlank @Size(max = 60) String batchNumber, // The batch identifier associated with this stock item.
        LocalDate expirationDate // The optional expiration date of this batch.
) {
}
