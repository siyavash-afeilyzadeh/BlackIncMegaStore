package com.black.blackincmegastore.inventories.service;

import com.black.blackincmegastore.inventories.dto.InventoryTransactionDto;
import com.black.blackincmegastore.inventories.dto.InventoryTransactionRequest;

import java.util.List;
import java.util.Optional;

public interface InventoryTransactionService{
    List<InventoryTransactionDto> findByItem(Long itemId);

    Optional<InventoryTransactionDto> register(Long itemId, InventoryTransactionRequest request);
}