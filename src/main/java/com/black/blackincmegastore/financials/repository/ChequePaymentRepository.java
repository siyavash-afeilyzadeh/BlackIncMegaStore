package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.ChequePayment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

/**
 * Provides persistence operations for cheque payments.
 */

@ApplicationScoped
public class ChequePaymentRepository extends BaseRepository<ChequePayment> {

    // Performs the cheque payment repository operation.
    public ChequePaymentRepository() {
    }

    // Performs the cheque payment repository operation.
    public ChequePaymentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Performs the entity type operation.
    protected Class<ChequePayment> entityType() {
        return ChequePayment.class;
    }
}
