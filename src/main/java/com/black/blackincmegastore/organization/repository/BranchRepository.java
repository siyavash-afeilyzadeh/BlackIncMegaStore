package com.black.blackincmegastore.organization.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.organization.entity.Branch;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
/**
 * Provides persistence queries for branches.
 */

@ApplicationScoped
public class BranchRepository extends BaseRepository<Branch> {

    // Creates a repository for container-managed persistence.
    public BranchRepository() {
    }

    // Creates a repository for container-managed persistence.
    public BranchRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Branch> entityType() {
        return Branch.class;
    }

    // Returns branches belonging to the specified organization.
    public List<Branch> findByOrganizationId(Long organizationId) {
        return entityManager
                .createQuery("select b from Branch b"
                        + " where b.organization.id = :organizationId"
                        + " order by b.id", Branch.class)
                .setParameter("organizationId", organizationId)
                .getResultList();
    }

    // Counts branches belonging to the specified organization.
    public long countByOrganizationId(Long organizationId) {
        return entityManager
                .createQuery("select count(b) from Branch b"
                        + " where b.organization.id = :organizationId", Long.class)
                .setParameter("organizationId", organizationId)
                .getSingleResult();
    }

    // Finds a branch by its code.
    public Optional<Branch> findByBranchCode(String branchCode) {
        return findOneBy("branchCode", branchCode);
    }
}
