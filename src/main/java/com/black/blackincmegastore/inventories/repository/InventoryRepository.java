package com.black.blackincmegastore.inventories.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.inventories.entity.Inventory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

@ApplicationScoped
public class InventoryRepository extends BaseRepository<Inventory> {
    public InventoryRepository(){}

    public InventoryRepository(EntityManager entityManager) {super(entityManager);}

    @Override
    protected Class<Inventory> entityType() {return Inventory.class;}

    public Optional<Inventory> findByName(String name) {
        return findOneBy("name", name);
    }
}