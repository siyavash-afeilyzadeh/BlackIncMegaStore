package com.black.blackincmegastore.inventories.dto;

import java.time.LocalDate;

/**
 * Provides the public representation of a product stock entry.
 */
public record InventoryItemDto(
        Long id, // The unique identifier of this resource.
        Long inventoryId, // The identifier of the associated inventory.
        Long productId, // The identifier of the associated product.
        String productName, // The display name of the associated product.
        Integer quantity, // The current number of units available in this stock item.
        Integer minimumQuantity, // The threshold below which this item is considered low in stock.
        String batchNumber, // The batch identifier associated with this stock item.
        LocalDate expirationDate // The optional expiration date of this batch.
) {
}
