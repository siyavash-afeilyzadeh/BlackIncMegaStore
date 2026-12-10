package com.black.blackincmegastore.inventories.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.inventories.dto.InventoryDto;
import com.black.blackincmegastore.inventories.dto.InventoryRequest;
import com.black.blackincmegastore.inventories.entity.Inventory;
import com.black.blackincmegastore.inventories.exception.DuplicateInventoryNameException;
import com.black.blackincmegastore.inventories.exception.InventoryNotEmptyException;
import com.black.blackincmegastore.inventories.mapper.InventoryMapper;
import com.black.blackincmegastore.inventories.repository.InventoryItemRepository;
import com.black.blackincmegastore.inventories.repository.InventoryRepository;
import com.black.blackincmegastore.inventories.service.InventoryService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implements inventory creation, retrieval, updates, and deletion rules.
 */
@ApplicationScoped
@Loggable
public class InventoryServiceImpl implements InventoryService {
    @Inject
    // Persists stock data and performs inventory item queries.
    private InventoryRepository repository;
    @Inject
    // Counts stock entries before an inventory can be deleted.
    private InventoryItemRepository itemRepository;
    @Inject
    // Converts entities and requests to DTOs.
    private InventoryMapper mapper;
    
    @Transactional
    @Override
    // Creates an inventory after checking that its name is unique.
    public InventoryDto create(InventoryRequest request) {
        checkNameIsFree(request.name(), null);
        Inventory inventory = mapper.toEntity(request);
        return mapper.toDto(repository.save(inventory));
    }

    @Override
    // Returns the inventory matching the supplied identifier, if present.
    public Optional<InventoryDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    // Returns all active records represented as DTOs.
    public List<InventoryDto> findAll() {return mapper.toDtoList(repository.findAll());}

    @Override
    // Returns all active records represented as DTOs.
    public PageResult<InventoryDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Updates an existing inventory after validating its name.
    public Optional<InventoryDto> update(Long id, InventoryRequest request) {
        return repository.findById(id)
                .map(inventory -> {
                    checkNameIsFree(request.name(), id);
                    mapper.updateEntity(request, inventory);
                    return mapper.toDto(inventory);
                });
    }

    @Transactional
    @Override
    // Deletes an inventory only when it contains no active stock entries.
    public Optional<InventoryDto> deleteById(Long id) {
        checkIsEmpty(id);
        return repository.findById(id)
                .map(inventory -> {
                    repository.delete(inventory);
                    return mapper.toDto(inventory);
                });
    }

    // Ensures no other inventory uses the requested name.
    private void checkNameIsFree(String name, Long currentId) {

        repository.findByName(name)
                .ifPresent(existing -> {

                    if (currentId == null || !existing.getId().equals(currentId)) {
                        throw new DuplicateInventoryNameException(
                                "Inventory name already exists: " + name
                        );
                    }
                });
    }

    // Ensures the inventory has no active stock entries before deletion.
    private void checkIsEmpty(Long inventoryId) {
        if (itemRepository.countByInventory(inventoryId) > 0) {
            throw new InventoryNotEmptyException(
                    "Inventory cannot be deleted because it contains items: " + inventoryId
            );
        }
    }}
