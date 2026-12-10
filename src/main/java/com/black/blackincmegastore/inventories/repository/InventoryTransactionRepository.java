package com.black.blackincmegastore.inventories.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.inventories.entity.InventoryTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * Provides persistence queries for inventory transaction history.
 */
@ApplicationScoped
public class InventoryTransactionRepository extends BaseRepository<InventoryTransaction> {
    // Counts ledger entries associated with the specified stock item.
    public long countByItem(Long itemId) {
        return entityManager.createQuery("select count(entry) from InventoryTransaction entry where entry.inventoryItem.id = :id", Long.class)
                .setParameter("id", itemId).getSingleResult();
    }
    // Creates the repository with the default persistence context.
    public InventoryTransactionRepository(){}

    // Creates the repository with the supplied persistence context.
    public InventoryTransactionRepository(EntityManager entityManager) {super(entityManager);}

    @Override
    // Returns the entity class managed by this repository.
    protected Class<InventoryTransaction> entityType() {return InventoryTransaction.class;}

    // Returns all ledger entries associated with the stock item.
    public List<InventoryTransaction> findByItem(Long itemId) {
        return entityManager
                .createQuery(
                        "select t from InventoryTransaction t" +
                                " where t.inventoryItem.id = :itemId" +
                                " order by t.id",
                        InventoryTransaction.class
                )
                .setParameter("itemId", itemId)
                .getResultList();
    }
}
