package com.black.blackincmegastore.orders.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.orders.entity.Order;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;

@ApplicationScoped
public class OrderRepository extends BaseRepository<Order> {

    public OrderRepository() {
    }

    public OrderRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    protected Class<Order> entityType() {
        return Order.class;
    }

    public List<Order> findByCustomer(Long customerId) {
        return entityManager
                .createQuery("select o from Order o"
                        + " where o.customer.id = :customerId"
                        + " order by o.id", Order.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

}
