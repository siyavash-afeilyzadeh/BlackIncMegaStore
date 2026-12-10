package com.black.blackincmegastore.inventories.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Carries the name and location used to create or update an inventory.
 */
public record InventoryRequest(
        @NotBlank @Size(max = 60) String name, // The unique display name of this inventory.
        @NotBlank @Size(max = 60) String location){
}
