package com.black.blackincmegastore.orders.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.orders.entity.Order;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
/**
 * Provides persistence queries for customer orders.
 */

@ApplicationScoped
public class OrderRepository extends BaseRepository<Order> {

    // Creates an order repository instance.
    public OrderRepository() {
    }

    // Creates an order repository instance.
    public OrderRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Order> entityType() {
        return Order.class;
    }

    // Returns orders belonging to the specified customer.
    public List<Order> findByCustomer(Long customerId) {
        return entityManager
                .createQuery("select o from Order o"
                        + " where o.customer.id = :customerId"
                        + " order by o.id", Order.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }

}
