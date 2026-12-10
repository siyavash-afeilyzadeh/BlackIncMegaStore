package com.black.blackincmegastore.inventories.dto;

import com.black.blackincmegastore.inventories.entity.enums.InventoryReferenceType;
import com.black.blackincmegastore.inventories.entity.enums.InventoryTransactionType;

import java.time.LocalDateTime;

public record InventoryTransactionDto(
        Long id,
        Long itemId,
        Integer quantity,
        InventoryTransactionType type,
        InventoryReferenceType referenceType,
        Long referenceId,
        String reason,
        LocalDateTime createdAt){
}