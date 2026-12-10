package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.BankAccount;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

/**
 * Provides persistence queries and locking for bank accounts.
 */

@ApplicationScoped
public class BankAccountRepository extends BaseRepository<BankAccount> {

    // Performs the bank account repository operation.
    public BankAccountRepository() {
    }

    // Performs the bank account repository operation.
    public BankAccountRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Performs the entity type operation.
    protected Class<BankAccount> entityType() {
        return BankAccount.class;
    }

    // Returns the find by account number result.
    public Optional<BankAccount> findByAccountNumber(String accountNumber) {
        return findOneBy("accountNumber", accountNumber);
    }

    // Returns accounts associated with the specified bank.
    public List<BankAccount> findByBank(Long bankId) {
        return entityManager
                .createQuery("select b from BankAccount b where b.bank.id = :bankId order by b.id", BankAccount.class)
                .setParameter("bankId", bankId)
                .getResultList();
    }

    // Performs the count by bank operation.
    public long countByBank(Long bankId) {
        return entityManager
                .createQuery("select count(b) from BankAccount b where b.bank.id = :bankId", Long.class)
                .setParameter("bankId", bankId)
                .getSingleResult();
    }


    // Returns the find by id for update result.
    public Optional<BankAccount> findByIdForUpdate(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return entityManager
                .createQuery("select ba from BankAccount ba where ba.id = :id", BankAccount.class)
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream()
                .findFirst();
    }
}
