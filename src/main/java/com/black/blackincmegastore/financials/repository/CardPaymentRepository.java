package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.CardPayment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

@ApplicationScoped
public class CardPaymentRepository extends BaseRepository<CardPayment> {

    public CardPaymentRepository() {
    }

    public CardPaymentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    protected Class<CardPayment> entityType() {
        return CardPayment.class;
    }
}
