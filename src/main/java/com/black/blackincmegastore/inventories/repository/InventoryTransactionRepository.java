package com.black.blackincmegastore.inventories.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.inventories.entity.InventoryTransaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;

@ApplicationScoped
public class InventoryTransactionRepository extends BaseRepository<InventoryTransaction> {
    public long countByItem(Long itemId) {
        return entityManager.createQuery("select count(entry) from InventoryTransaction entry where entry.inventoryItem.id = :id", Long.class)
                .setParameter("id", itemId).getSingleResult();
    }
    public InventoryTransactionRepository(){}

    public InventoryTransactionRepository(EntityManager entityManager) {super(entityManager);}

    @Override
    protected Class<InventoryTransaction> entityType() {return InventoryTransaction.class;}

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
