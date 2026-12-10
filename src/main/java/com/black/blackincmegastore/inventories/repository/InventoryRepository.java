package com.black.blackincmegastore.inventories.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.inventories.entity.Inventory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

/**
 * Provides persistence queries for inventory locations.
 */
@ApplicationScoped
public class InventoryRepository extends BaseRepository<Inventory> {
    // Creates the repository with the default persistence context.
    public InventoryRepository(){}

    // Creates the repository with the supplied persistence context.
    public InventoryRepository(EntityManager entityManager) {super(entityManager);}

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Inventory> entityType() {return Inventory.class;}

    // Finds an inventory by its unique name.
    public Optional<Inventory> findByName(String name) {
        return findOneBy("name", name);
    }
}
