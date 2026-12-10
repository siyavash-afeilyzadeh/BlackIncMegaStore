package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.CardPayment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

/**
 * Provides persistence operations for card payments.
 */

@ApplicationScoped
public class CardPaymentRepository extends BaseRepository<CardPayment> {

    // Performs the card payment repository operation.
    public CardPaymentRepository() {
    }

    // Performs the card payment repository operation.
    public CardPaymentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Performs the entity type operation.
    protected Class<CardPayment> entityType() {
        return CardPayment.class;
    }
}
