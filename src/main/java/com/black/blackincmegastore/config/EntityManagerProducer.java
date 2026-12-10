package com.black.blackincmegastore.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Provides the application-managed EntityManager instance.
 */
@ApplicationScoped
public class EntityManagerProducer {

    /**
     * Produces an EntityManager associated with the storePU persistence unit.
     */
    // Persistence context used to execute database operations.
    @Produces
    @PersistenceContext(unitName = "storePU")
    private EntityManager entityManager;
}
