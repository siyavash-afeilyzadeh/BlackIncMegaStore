package com.black.blackincmegastore.core.repository;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.entity.BaseEntity;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.Table;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import java.util.List;
import java.util.Optional;

/**
 * Provides common JPA persistence operations for a specific entity type.
 * <p>
 * Subclasses supply {@link #entityType()} and may expose additional
 * entity-specific queries. Operations use the injected or constructor-provided
 * {@link EntityManager}.
 *
 * @param <T> the entity type managed by this repository
 */
public abstract class BaseRepository<T extends BaseEntity> {

    // Persistence context used to execute database operations.
    @Inject
    protected EntityManager entityManager;

    // Creates a repository for container-managed persistence.
    protected BaseRepository() {
    }

    // Creates a repository with the supplied persistence context.
    protected BaseRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // Returns the entity class managed by this repository.
    protected abstract Class<T> entityType();

    // Returns the JPA entity name managed by this repository.
    protected String entityName() {
        return entityManager.getMetamodel().entity(entityType()).getName();
    }

    // Persists a new entity and returns it.
    public T save(T entity) {
        entityManager.persist(entity);
        return entity;
    }

    // Merges entity changes into the persistence context.
    public T update(T entity){
        return entityManager.merge(entity);
    }

    // Finds an entity by its identifier.
    public Optional<T> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return entityManager
                .createQuery("select e from " + entityName() + " e where e.id = :id", entityType())
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    // Returns all entities in identifier order.
    public List<T> findAll() {
        return entityManager
                .createQuery("select e from " + entityName() + " e order by e.id", entityType())
                .getResultList();
    }

    // Finds and locks an entity for update.
    public Optional<T> findByIdForUpdate(Long id) {
        if (id == null) return Optional.empty();
        return entityManager.createQuery("select e from " + entityName() + " e where e.id = :id", entityType())
                .setParameter("id", id)
                .setLockMode(LockModeType.PESSIMISTIC_WRITE)
                .getResultStream().findFirst();
    }

    // Returns all entities in identifier order.
    public List<T> findAll(int page, int size) {
        if (page < 0) {
            throw new IllegalArgumentException("page must not be negative: " + page);
        }
        if (size < 1) {
            throw new IllegalArgumentException("size must be at least 1: " + size);
        }
        return entityManager
                .createQuery("select e from " + entityName() + " e order by e.id", entityType())
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    // Returns one page of entities with pagination metadata.
    public PageResult<T> findPage(int page, int size) {
        return PageResult.of(findAll(page, size), page, size, count());
    }

    // Counts entities managed by this repository.
    public long count() {
        return entityManager
                .createQuery("select count(e) from " + entityName() + " e", Long.class)
                .getSingleResult();
    }

    // Removes the specified entity.
    public void delete(T entity) {
        entityManager.remove(entity);
    }

    // Removes the specified entity.
    public boolean delete(Long id) {
        return findById(id)
                .map(entity -> {
                    entityManager.remove(entity);
                    return true;
                })
                .orElse(false);
    }

    // Restores a logically deleted entity by its identifier.
    public Optional<T> restore(Long id) {
        if (id == null) {
            return Optional.empty();
        }

        int restored = entityManager
                .createNativeQuery("update " + tableName()
                        + " set deleted = false, deleted_at = null, version = version + 1"
                        + " where id = ?1")
                .setParameter(1, id)
                .executeUpdate();

        return restored == 1 ? findById(id) : Optional.empty();
    }

    // Returns the mapped table name required for restoration.
    private String tableName() {
        Table table = entityType().getAnnotation(Table.class);
        if (table == null || table.name().isBlank()) {
            throw new IllegalStateException(
                    entityName() + " needs @Table(name = ...) before it can be restored");
        }
        return table.name();
    }

    // Finds the first entity whose field matches the supplied value.
    protected Optional<T> findOneBy(String field, Object value) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<T> query = builder.createQuery(entityType());
        Root<T> root = query.from(entityType());

        query.select(root).where(builder.equal(root.get(field), value));

        return entityManager.createQuery(query).getResultStream().findFirst();
    }
}
