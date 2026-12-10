package com.black.blackincmegastore.inventories.dto;

import com.black.blackincmegastore.inventories.entity.enums.InventoryReferenceType;
import com.black.blackincmegastore.inventories.entity.enums.InventoryTransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


/**
 * Carries the quantity, type, reference, and reason for a stock movement.
 */
public record InventoryTransactionRequest(
        @NotNull Integer quantity, // The quantity added, removed, returned, or adjusted by this ledger entry.
        @NotNull InventoryTransactionType type, // The type of stock movement.
        @NotNull InventoryReferenceType referenceType, // The category of the external or manual reference for this movement.
        Long referenceId, // The identifier of the related order or other reference, when available.
        @NotBlank @Size(max = 150)String reason // The explanation for the stock movement.
) {
}
