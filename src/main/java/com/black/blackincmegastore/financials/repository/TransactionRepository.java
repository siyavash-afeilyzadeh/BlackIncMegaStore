package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.Transaction;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * Provides ledger queries for bank accounts and cashier cashboxes.
 */

@ApplicationScoped
public class TransactionRepository extends BaseRepository<Transaction> {

    // Performs the transaction repository operation.
    public TransactionRepository() {
    }

    // Performs the transaction repository operation.
    public TransactionRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Performs the entity type operation.
    protected Class<Transaction> entityType() {
        return Transaction.class;
    }

    // Returns transactions recorded for the specified cashbox.
    public List<Transaction> findByCashbox(Long id) {
        return entityManager.createQuery("select entry from Transaction entry where entry.bankAccount is null"
                + " and entry.cashier.id = :id order by entry.id", Transaction.class)
                .setParameter("id", id).getResultList();
    }

    // Returns transactions recorded for the specified bank account.
    public List<Transaction> findByBankAccount(Long bankAccountId) {
        return entityManager
                .createQuery("select t from Transaction t where t.bankAccount.id = :bankAccountId order by t.id",
                        Transaction.class)
                .setParameter("bankAccountId", bankAccountId)
                .getResultList();
    }
}
