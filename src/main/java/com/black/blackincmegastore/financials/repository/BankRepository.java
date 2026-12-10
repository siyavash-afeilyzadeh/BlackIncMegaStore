package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.Bank;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

@ApplicationScoped
public class BankRepository extends BaseRepository<Bank> {

    public BankRepository() {
    }

    public BankRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    protected Class<Bank> entityType() {
        return Bank.class;
    }

    public Optional<Bank> findByCode(String code) {
        return findOneBy("bankCode", code);
    }
}
