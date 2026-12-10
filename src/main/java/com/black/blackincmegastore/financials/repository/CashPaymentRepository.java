package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.CashPayment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

/**
 * Provides persistence operations for cash payments.
 */

@ApplicationScoped
public class CashPaymentRepository extends BaseRepository<CashPayment> {

    // Performs the cash payment repository operation.
    public CashPaymentRepository() {
    }

    // Performs the cash payment repository operation.
    public CashPaymentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Performs the entity type operation.
    protected Class<CashPayment> entityType() {
        return CashPayment.class;
    }
}
