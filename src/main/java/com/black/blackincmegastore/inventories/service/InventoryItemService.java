package com.black.blackincmegastore.inventories.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.inventories.dto.InventoryItemDto;
import com.black.blackincmegastore.inventories.dto.InventoryItemRequest;

import java.util.List;

/**
 * Defines operations for managing inventory items and stock queries.
 */
public interface InventoryItemService extends BaseService<InventoryItemRequest,InventoryItemDto> {

    List<InventoryItemDto> findByInventory(Long inventoryId);

    List<InventoryItemDto> findLowStock();
}
