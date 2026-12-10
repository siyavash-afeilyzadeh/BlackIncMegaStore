package com.black.blackincmegastore.organization.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.organization.entity.Organization;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;
/**
 * Provides persistence queries for organizations.
 */

@ApplicationScoped
public class OrganizationRepository extends BaseRepository<Organization> {

    // Creates a repository for container-managed persistence.
    public OrganizationRepository() {
    }

    // Creates a repository for container-managed persistence.
    public OrganizationRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Organization> entityType() {
        return Organization.class;
    }

    // Finds an organization by its registration number.
    public Optional<Organization> findByRegistrationNumber(String registrationNumber) {
        return findOneBy("registrationNumber", registrationNumber);
    }
}
