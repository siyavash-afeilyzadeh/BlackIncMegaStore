package com.black.blackincmegastore.financials.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.financials.entity.Payment;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class PaymentRepository extends BaseRepository<Payment> {

    public PaymentRepository() {
    }

    public PaymentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    protected Class<Payment> entityType() {
        return Payment.class;
    }

    public Optional<Long> findOrderId(Long id) {
        return entityManager.createQuery("select payment.orderId from Payment payment where payment.id = :id", Long.class)
                .setParameter("id", id).getResultStream().findFirst();
    }

    public boolean hasCashboxPayments(Long id) {
        return entityManager.createQuery("select count(payment) from CashPayment payment where payment.cashier.id = :id"
                + " and payment.status in (com.mftplus.mftonlinestoreee.financials.entity.enums.PaymentStatus.PENDING,"
                + " com.mftplus.mftonlinestoreee.financials.entity.enums.PaymentStatus.COMPLETED)", Long.class)
                .setParameter("id", id).getSingleResult() > 0;
    }

    public boolean hasAccountPayments(Long id) {
        return entityManager.createQuery("select count(payment) from Payment payment where payment.bankAccount.id = :id"
                + " and payment.status in (com.mftplus.mftonlinestoreee.financials.entity.enums.PaymentStatus.PENDING,"
                + " com.mftplus.mftonlinestoreee.financials.entity.enums.PaymentStatus.COMPLETED)", Long.class)
                .setParameter("id", id).getSingleResult() > 0;
    }


    public List<Payment> findByOrder(Long orderId) {
        return entityManager
                .createQuery("select p from Payment p where p.orderId = :orderId order by p.id", Payment.class)
                .setParameter("orderId", orderId)
                .getResultList();
    }
}
