package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.CashPayment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class CashPaymentRepository extends BaseRepository<CashPayment> {

    public CashPaymentRepository() {
    }

    public CashPaymentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    protected Class<CashPayment> entityType() {
        return CashPayment.class;
    }
}
