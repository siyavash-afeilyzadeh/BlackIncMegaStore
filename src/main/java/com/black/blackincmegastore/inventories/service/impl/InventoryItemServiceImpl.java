package com.black.blackincmegastore.inventories.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.inventories.dto.InventoryItemDto;
import com.black.blackincmegastore.inventories.dto.InventoryItemRequest;
import com.black.blackincmegastore.inventories.entity.Inventory;
import com.black.blackincmegastore.inventories.entity.InventoryItem;
import com.black.blackincmegastore.inventories.exception.DuplicateInventoryItemException;
import com.black.blackincmegastore.inventories.exception.InventoryNotFoundException;
import com.black.blackincmegastore.inventories.exception.ProductNotFoundException;
import com.black.blackincmegastore.inventories.exception.StockNotEmptyException;
import com.black.blackincmegastore.inventories.mapper.InventoryItemMapper;
import com.black.blackincmegastore.inventories.repository.InventoryItemRepository;
import com.black.blackincmegastore.inventories.repository.InventoryRepository;
import com.black.blackincmegastore.inventories.repository.InventoryTransactionRepository;
import com.black.blackincmegastore.inventories.service.InventoryItemService;
import com.black.blackincmegastore.products.entity.Product;
import com.black.blackincmegastore.products.repository.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
@Loggable
public class InventoryItemServiceImpl implements InventoryItemService {
    @Inject
    private InventoryTransactionRepository transactions;
    @Inject
    private InventoryItemRepository repository;

    @Inject
    private InventoryRepository inventoryRepository;

    @Inject
    private ProductRepository productRepository;

    @Inject
    private InventoryItemMapper mapper;

    @Transactional
    @Override
    public InventoryItemDto create(InventoryItemRequest request) {

        Inventory inventory = loadInventory(request.inventoryId());

        Product product = loadProduct(request.productId());

        checkIsUnique(request.inventoryId(), request.productId(), null);

        InventoryItem item = mapper.toEntity(request);

        item.setInventory(inventory);
        item.setProduct(product);
        item.setQuantity(0);

        repository.save(item);

        return mapper.toDto(item);
    }

    @Transactional
    @Override
    public Optional<InventoryItemDto> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto);
    }

    @Transactional
    @Override
    public List<InventoryItemDto> findAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }


    @Transactional
    @Override
    public PageResult<InventoryItemDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    public Optional<InventoryItemDto> update(Long id, InventoryItemRequest request) {

        Inventory inventory = loadInventory(request.inventoryId());

        Product product = loadProduct(request.productId());

        checkIsUnique(request.inventoryId(), request.productId(), id);

        return repository.findById(id)
                .map(item -> {
                    if (!item.getInventory().getId().equals(inventory.getId()) || !item.getProduct().getId().equals(product.getId()))
                        throw new jakarta.ws.rs.BadRequestException("Inventory and product cannot be changed; register a separate stock item");
                    item.setInventory(inventory);
                    item.setProduct(product);
                    item.setMinimumQuantity(request.minimumQuantity());
                    item.setBatchNumber(request.batchNumber());
                    item.setExpirationDate(request.expirationDate());
                    repository.update(item);
                    return mapper.toDto(item);
                });
    }

    @Transactional
    @Override
    public Optional<InventoryItemDto> deleteById(Long id) {

        return repository.findById(id)
                .map(item -> {

                    if (item.getQuantity() != 0) {
                        throw new StockNotEmptyException(
                                "Inventory item cannot be deleted while stock is not zero: " + id
                        );
                    }
                    if (transactions.countByItem(id) > 0)
                        throw new jakarta.ws.rs.BadRequestException("A stock item with ledger history cannot be deleted");

                    repository.delete(item);

                    return mapper.toDto(item);
                });
    }

    @Transactional
    @Override
    public List<InventoryItemDto> findByInventory(Long inventoryId) {

        return repository.findByInventory(inventoryId)
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public List<InventoryItemDto> findLowStock() {

        return repository.findLowStock()
                .stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    private Inventory loadInventory(Long inventoryId) {

        return inventoryRepository.findById(inventoryId)
                .orElseThrow(() ->
                        new InventoryNotFoundException(
                                "Inventory not found: " + inventoryId
                        )
                );
    }

    private Product loadProduct(Long productId) {

        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ProductNotFoundException(
                                "Product not found: " + productId
                        )
                );
    }

    private void checkIsUnique(
            Long inventoryId,
            Long productId,
            Long currentId
    ) {

        repository.findByInventoryAndProduct(inventoryId, productId)
                .ifPresent(existing -> {

                    if (currentId == null ||
                            !existing.getId().equals(currentId)) {

                        throw new DuplicateInventoryItemException(
                                "Product already exists in this inventory"
                        );
                    }
                });
    }
}
