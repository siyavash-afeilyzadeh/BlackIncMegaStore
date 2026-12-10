package com.black.blackincmegastore.inventories.dto;

import com.black.blackincmegastore.inventories.entity.enums.InventoryReferenceType;
import com.black.blackincmegastore.inventories.entity.enums.InventoryTransactionType;

import java.time.LocalDateTime;

/**
 * Provides the public representation of a recorded stock movement.
 */
public record InventoryTransactionDto(
        Long id, // The unique identifier of this resource.
        Long itemId, // The identifier of the affected stock item.
        Integer quantity, // The quantity added, removed, returned, or adjusted by this ledger entry.
        InventoryTransactionType type, // The type of stock movement.
        InventoryReferenceType referenceType, // The category of the external or manual reference for this movement.
        Long referenceId, // The identifier of the related order or other reference, when available.
        String reason, // The human-readable explanation for this stock movement.
        LocalDateTime createdAt){
}
