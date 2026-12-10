package com.black.blackincmegastore.organization.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.organization.entity.Department;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
/**
 * Provides persistence queries for departments.
 */

@ApplicationScoped
public class DepartmentRepository extends BaseRepository<Department> {

    // Creates a repository for container-managed persistence.
    public DepartmentRepository() {
    }

    // Creates a repository for container-managed persistence.
    public DepartmentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Department> entityType() {
        return Department.class;
    }

    // Returns departments belonging to the specified branch.
    public List<Department> findByBranchId(Long branchId) {
        return entityManager
                .createQuery("select d from Department d"
                        + " where d.branch.id = :branchId"
                        + " order by d.id", Department.class)
                .setParameter("branchId", branchId)
                .getResultList();
    }

    // Counts departments belonging to the specified branch.
    public long countByBranchId(Long branchId) {
        return entityManager
                .createQuery("select count(d) from Department d"
                        + " where d.branch.id = :branchId", Long.class)
                .setParameter("branchId", branchId)
                .getSingleResult();
    }

    // Finds a department by branch and department code.
    public Optional<Department> findByBranchIdAndCode(Long branchId, String code) {
        return entityManager
                .createQuery("select d from Department d"
                        + " where d.branch.id = :branchId and d.code = :code", Department.class)
                .setParameter("branchId", branchId)
                .setParameter("code", code)
                .getResultStream()
                .findFirst();
    }

    // Returns departments that include the specified employee.
    public List<Department> findByEmployeeId(Long userId) {
        return entityManager
                .createQuery("select d from Department d join d.employees e"
                        + " where e.id = :userId"
                        + " order by d.id", Department.class)
                .setParameter("userId", userId)
                .getResultList();
    }
}
