package com.black.blackincmegastore.inventories.dto;

/**
 * Provides the public representation of an inventory.
 */
public record InventoryDto(
        Long id, // The unique identifier of this resource.
        String name, // The unique display name of this inventory.
        String location // The inventory location.
) {

}
