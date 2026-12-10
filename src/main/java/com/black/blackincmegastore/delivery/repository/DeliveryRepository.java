package com.black.blackincmegastore.delivery.repository;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.delivery.entity.Delivery;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;


/** Provides delivery persistence operations and delivery-specific queries. */
@ApplicationScoped
public class DeliveryRepository extends BaseRepository<Delivery> {

    /** Creates the repository for container-managed entity-manager injection. */
    // Creates the repository for container-managed persistence.
    public DeliveryRepository() {

    }

    /**
     * Creates the repository with an entity manager, primarily for isolated tests.
     *
     * @param entityManager persistence context used by this repository
     */
    // Creates a repository with the supplied persistence context.
    public DeliveryRepository(EntityManager entityManager) {
        super(entityManager);
    }

    /** Returns the entity type managed by this repository. */
    @Override
    // Returns the entity class managed by this repository.
    protected Class<Delivery> entityType() {
        return Delivery.class;
    }

    /** Finds the associated order identifier without loading the complete order. */
    // Finds the associated order identifier without loading the complete order.
    public Optional<Long> findOrderId(Long id) {
        return entityManager.createQuery("select delivery.order.id from Delivery delivery where delivery.id = :id", Long.class)
                .setParameter("id", id).getResultStream().findFirst();
    }

    /** Finds an active delivery by its tracking number. */
    // Finds an active delivery by its tracking number.
    public Optional<Delivery> findByTrackingNumber(String trackingNumber) {
        return entityManager
                .createQuery("select d from Delivery d where d.trackingNumber =:trackingNumber", Delivery.class)
                .setParameter("trackingNumber", trackingNumber)
                .getResultStream()
                .findFirst();
    }

    /** Lists active deliveries assigned to a courier in identifier order. */
    // Finds deliveries assigned to the specified courier.
    public List<Delivery> findByCourier(Long courierId) {
        return entityManager
                .createQuery("select d from Delivery d where d.courier.id=:courierId order by d.id", Delivery.class)
                .setParameter("courierId", courierId)
                .getResultList();
    }

    /**
     * Returns one page of active deliveries assigned to a courier.
     *
     * @throws IllegalArgumentException if the page or size is invalid
     */
    // Returns a page of deliveries assigned to the specified courier.
    public PageResult<Delivery> findPageByCourier(Long courierId, int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must not be negative: " + page);
        }
        if (size < 1) {
            throw new IllegalArgumentException("size must be at least 1: " + size);
        }
        List<Delivery> content = entityManager
                .createQuery("select d from Delivery d where d.courier.id = :courierId order by d.id", Delivery.class)
                .setParameter("courierId", courierId)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
        long total = entityManager
                .createQuery("select count(d) from Delivery d where d.courier.id = :courierId", Long.class)
                .setParameter("courierId", courierId)
                .getSingleResult();
        return PageResult.of(content, page, size, total);
    }

    /** Counts every delivery reference, including soft-deleted deliveries. */
    // Counts delivery references for the specified courier.
    public long countAllByCourier(Long courierId) {
        return ((Number) entityManager
                .createNativeQuery("select count(*) from deliveries where courier_id = :courierId")
                .setParameter("courierId", courierId)
                .getSingleResult())
                .longValue();
    }

    /** Flushes pending changes so database uniqueness violations can be mapped to a conflict. */
    // Flushes pending persistence changes to the database.
    public void flush() {
        entityManager.flush();
    }

}
