package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.Payment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Provides payment lookups used by invoice posting and payment safeguards.
 */

@ApplicationScoped
public class PaymentRepository extends BaseRepository<Payment> {

    // Performs the payment repository operation.
    public PaymentRepository() {
    }

    // Performs the payment repository operation.
    public PaymentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Performs the entity type operation.
    protected Class<Payment> entityType() {
        return Payment.class;
    }

    // Returns the find order id result.
    public Optional<Long> findOrderId(Long id) {
        return entityManager.createQuery("select payment.orderId from Payment payment where payment.id = :id", Long.class)
                .setParameter("id", id).getResultStream().findFirst();
    }

    // Performs the has cashbox payments operation.
    public boolean hasCashboxPayments(Long id) {
        return entityManager.createQuery("select count(payment) from CashPayment payment where payment.cashier.id = :id"
                + " and payment.status in (com.black.blackincmegastore.financials.entity.enums.PaymentStatus.PENDING,"
                + " com.black.blackincmegastore.financials.entity.enums.PaymentStatus.COMPLETED)", Long.class)
                .setParameter("id", id).getSingleResult() > 0;
    }

    // Performs the has account payments operation.
    public boolean hasAccountPayments(Long id) {
        return entityManager.createQuery("select count(payment) from Payment payment where payment.bankAccount.id = :id"
                + " and payment.status in (com.black.blackincmegastore.financials.entity.enums.PaymentStatus.PENDING,"
                + " com.black.blackincmegastore.financials.entity.enums.PaymentStatus.COMPLETED)", Long.class)
                .setParameter("id", id).getSingleResult() > 0;
    }


    // Returns payments associated with the specified invoice.
    public List<Payment> findByOrder(Long orderId) {
        return entityManager
                .createQuery("select p from Payment p where p.orderId = :orderId order by p.id", Payment.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }
}
