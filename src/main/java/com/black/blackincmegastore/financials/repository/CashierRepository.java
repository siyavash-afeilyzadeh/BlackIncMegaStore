package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.Cashier;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

@ApplicationScoped
public class CashierRepository extends BaseRepository<Cashier> {

    public CashierRepository() {
    }

    public CashierRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    protected Class<Cashier> entityType() {
        return Cashier.class;
    }

    public Optional<Cashier> findByEmployeeCode(String employeeCode) {
        return findOneBy("employeeCode", employeeCode);
    }
}
