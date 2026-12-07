package com.black.blackincmegastore.delivery.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.delivery.entity.Courier;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

/** Provides courier persistence operations and email lookup. */
@ApplicationScoped
public class CourierRepository extends BaseRepository<Courier> {
    /** Creates the repository for container-managed entity-manager injection. */
    public CourierRepository() {

    }

    /**
     * Creates the repository with an entity manager, primarily for isolated tests.
     *
     * @param entityManager persistence context used by this repository
     */
    public CourierRepository(EntityManager entityManager) {
        super(entityManager);
    }

    /** Returns the entity type managed by this repository. */
    @Override
    protected Class<Courier> entityType() {
        return Courier.class;
    }

    /** Finds an active courier by email address. */
    public Optional<Courier> findByEmail(String email) {
        return entityManager
                .createQuery("select c from Courier c where c.email =:email", Courier.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst();
    }


}
