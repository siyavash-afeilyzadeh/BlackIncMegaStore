package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.Cashier;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

/**
 * Provides persistence operations for cashier cashboxes.
 */

@ApplicationScoped
public class CashierRepository extends BaseRepository<Cashier> {

    // Performs the cashier repository operation.
    public CashierRepository() {
    }

    // Performs the cashier repository operation.
    public CashierRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Performs the entity type operation.
    protected Class<Cashier> entityType() {
        return Cashier.class;
    }

    // Returns the find by employee code result.
    public Optional<Cashier> findByEmployeeCode(String employeeCode) {
        return findOneBy("employeeCode", employeeCode);
    }
}
