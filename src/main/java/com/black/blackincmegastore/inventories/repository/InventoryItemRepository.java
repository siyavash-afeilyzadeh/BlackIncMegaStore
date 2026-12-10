package com.black.blackincmegastore.inventories.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.inventories.entity.InventoryItem;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class InventoryItemRepository extends  BaseRepository<InventoryItem> {
    public InventoryItemRepository(){}

    public InventoryItemRepository(EntityManager entityManager) {super(entityManager);}

    @Override
    protected Class<InventoryItem> entityType() {return InventoryItem.class;}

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

    public Optional<InventoryItem> findByInventoryAndProductForUpdate(Long inventoryId, Long productId) {
        return entityManager.createQuery("select item from InventoryItem item where item.inventory.id = :inventoryId"
                        + " and item.product.id = :productId", InventoryItem.class)
                .setParameter("inventoryId", inventoryId).setParameter("productId", productId)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE).getResultStream().findFirst();
    }

    public Optional<InventoryItem> restoreEmptyItem(Long inventoryId, Long productId) {
        List<?> ids = entityManager.createNativeQuery("select id from inventory_items where inventory_id = ?1"
                        + " and product_id = ?2 and deleted = true and quantity = 0")
                .setParameter(1, inventoryId).setParameter(2, productId).getResultList();
        return ids.isEmpty() ? Optional.empty() : restore(((Number) ids.get(0)).longValue());
    }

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
