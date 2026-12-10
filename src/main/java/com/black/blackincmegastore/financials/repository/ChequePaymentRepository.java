package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.ChequePayment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class ChequePaymentRepository extends BaseRepository<ChequePayment> {

    public ChequePaymentRepository() {
    }

    public ChequePaymentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    protected Class<ChequePayment> entityType() {
        return ChequePayment.class;
    }
}
