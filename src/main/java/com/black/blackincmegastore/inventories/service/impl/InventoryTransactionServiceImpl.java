package com.black.blackincmegastore.inventories.service.impl;

import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.inventories.dto.InventoryTransactionDto;
import com.black.blackincmegastore.inventories.dto.InventoryTransactionRequest;
import com.black.blackincmegastore.inventories.entity.InventoryItem;
import com.black.blackincmegastore.inventories.entity.InventoryTransaction;
import com.black.blackincmegastore.inventories.entity.enums.InventoryTransactionType;
import com.black.blackincmegastore.inventories.exception.InsufficientStockException;
import com.black.blackincmegastore.inventories.exception.InvalidQuantityException;
import com.black.blackincmegastore.inventories.mapper.InventoryTransactionMapper;
import com.black.blackincmegastore.inventories.repository.InventoryItemRepository;
import com.black.blackincmegastore.inventories.repository.InventoryTransactionRepository;
import com.black.blackincmegastore.inventories.service.InventoryTransactionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implements inventory ledger queries and transactional stock updates.
 */
@ApplicationScoped
@Loggable
public class InventoryTransactionServiceImpl implements InventoryTransactionService {

    @Inject
    // Persists stock data and performs inventory item queries.
    private InventoryTransactionRepository repository;

    @Inject
    // Locks and updates inventory items affected by stock movements.
    private InventoryItemRepository inventoryItemRepository;

    @Inject
    // Converts entities and requests to DTOs.
    private InventoryTransactionMapper mapper;

    @Transactional
    @Override
    // Returns all ledger entries associated with the stock item.
    public List<InventoryTransactionDto> findByItem(Long itemId) {

        return repository.findByItem(itemId)
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    // Validates and performs the register operation.
    public Optional<InventoryTransactionDto> register(
            Long itemId,
            InventoryTransactionRequest request
    ) {

        Optional<InventoryItem> optionalItem =
                inventoryItemRepository.findByIdForUpdate(itemId);

        if (optionalItem.isEmpty()) {
            return Optional.empty();
        }

        InventoryItem item = optionalItem.get();

        applyQuantity(item, request);

        inventoryItemRepository.update(item);

        InventoryTransaction transaction =
                mapper.toEntity(request);

        transaction.setInventoryItem(item);

        repository.save(transaction);

        return Optional.of(mapper.toDto(transaction));
    }

    // Validates the movement quantity and applies its signed effect to the item balance.
    private void applyQuantity(
            InventoryItem item,
            InventoryTransactionRequest request
    ) {

        int quantity = request.quantity();

        InventoryTransactionType type =
                request.type();

        if (type == InventoryTransactionType.IN ||
                type == InventoryTransactionType.OUT ||
                type == InventoryTransactionType.RETURN) {

            if (quantity <= 0) {
                throw new InvalidQuantityException(
                        "Quantity must be greater than zero"
                );
            }
        }

        if (type == InventoryTransactionType.ADJUSTMENT &&
                quantity == 0) {

            throw new InvalidQuantityException(
                    "Adjustment quantity cannot be zero"
            );
        }

        int newQuantity;

        switch (type) {

            case IN:
                newQuantity = item.getQuantity() + quantity;
                break;

            case RETURN:
                newQuantity = item.getQuantity() + quantity;
                break;

            case OUT:
                newQuantity = item.getQuantity() - quantity;
                break;

            case ADJUSTMENT:
                newQuantity = item.getQuantity() + quantity;
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported transaction type: " + type
                );
        }

        if (newQuantity < 0) {
            throw new InsufficientStockException(
                    "Insufficient stock for item: " +
                            item.getId()
            );
        }

        item.setQuantity(newQuantity);
    }
}
