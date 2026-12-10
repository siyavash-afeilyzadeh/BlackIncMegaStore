package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.Bank;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

/**
 * Provides persistence queries for banks.
 */

@ApplicationScoped
public class BankRepository extends BaseRepository<Bank> {

    // Performs the bank repository operation.
    public BankRepository() {
    }

    // Performs the bank repository operation.
    public BankRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Performs the entity type operation.
    protected Class<Bank> entityType() {
        return Bank.class;
    }

    // Returns the find by code result.
    public Optional<Bank> findByCode(String code) {
        return findOneBy("bankCode", code);
    }
}
