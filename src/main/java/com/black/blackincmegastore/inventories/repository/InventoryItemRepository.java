package com.black.blackincmegastore.inventories.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.inventories.entity.InventoryItem;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

/**
 * Provides persistence queries for inventory items and stock levels.
 */
@ApplicationScoped
public class InventoryItemRepository extends  BaseRepository<InventoryItem> {
    // Creates the repository with the default persistence context.
    public InventoryItemRepository(){}

    // Creates the repository with the supplied persistence context.
    public InventoryItemRepository(EntityManager entityManager) {super(entityManager);}

    @Override
    // Returns the entity class managed by this repository.
    protected Class<InventoryItem> entityType() {return InventoryItem.class;}

    // Returns stock entries belonging to the specified inventory in identifier order.
    public List<InventoryItem> findByInventory(Long inventoryId) {
        return entityManager
                .createQuery(
                        "select i from InventoryItem i" +
                                " where i.inventory.id = :inventoryId" +
                                " order by i.id",
                        InventoryItem.class
                )
                .setParameter("inventoryId", inventoryId)
                .getResultList();
    }

    // Finds the stock entry for a product within the specified inventory.
    public Optional<InventoryItem> findByInventoryAndProduct(Long inventoryId, Long productId) {
        return entityManager
                .createQuery(
                        "select i from InventoryItem i" +
                                " where i.inventory.id = :inventoryId" +
                                " and i.product.id = :productId",
                        InventoryItem.class
                )
                .setParameter("inventoryId", inventoryId)
                .setParameter("productId", productId)
                .getResultStream()
                .findFirst();
    }

    // Returns stock entries whose quantity is below the configured minimum.
    public List<InventoryItem> findLowStock() {
        return entityManager
                .createQuery(
                        "select i from InventoryItem i" +
                                " where i.quantity < i.minimumQuantity" +
                                " order by i.id",
                        InventoryItem.class
                )
                .getResultList();
    }

    // Finds and locks the matching stock entry for a quantity update.
    public Optional<InventoryItem> findByInventoryAndProductForUpdate(Long inventoryId, Long productId) {
        return entityManager.createQuery("select item from InventoryItem item where item.inventory.id = :inventoryId"
                        + " and item.product.id = :productId", InventoryItem.class)
                .setParameter("inventoryId", inventoryId).setParameter("productId", productId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultStream().findFirst();
    }

    // Validates and performs the restore empty item operation.
    public Optional<InventoryItem> restoreEmptyItem(Long inventoryId, Long productId) {
        List<?> ids = entityManager.createNativeQuery("select id from inventory_items where inventory_id = ?1"
                        + " and product_id = ?2 and deleted = true and quantity = 0")
                .setParameter(1, inventoryId).setParameter(2, productId).getResultList();
        return ids.isEmpty() ? Optional.empty() : restore(((Number) ids.get(0)).longValue());
    }

    // Counts active stock entries in the specified inventory.
    public long countByInventory(Long inventoryId) {
        return entityManager
                .createQuery(
                        "select count(i) from InventoryItem i" +
                                " where i.inventory.id = :inventoryId",
                        Long.class
                )
                .setParameter("inventoryId", inventoryId)
                .getSingleResult();
    }
}
