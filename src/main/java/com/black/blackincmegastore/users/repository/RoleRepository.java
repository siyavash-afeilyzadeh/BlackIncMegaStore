package com.black.blackincmegastore.users.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.users.entity.Role;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

/**
 * Provides persistence queries for roles.
 */
@ApplicationScoped
public class RoleRepository extends BaseRepository<Role> {

    // Creates a role repository instance.
    public RoleRepository() {
    }

    // Creates a role repository instance.
    public RoleRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Role> entityType() {
        return Role.class;
    }

    // Finds a role by its name.
    public Optional<Role> findByName(String name) {
        return entityManager
                .createQuery("select r from Role r"
                        + " where r.name= :name", Role.class)
                .setParameter("name", name)
                .getResultStream()
                .findFirst();
    }
}
