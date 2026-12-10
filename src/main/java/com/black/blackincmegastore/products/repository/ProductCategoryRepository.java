package com.black.blackincmegastore.products.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.products.entity.ProductCategory;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
/**
 * Provides persistence queries for product categories.
 */

@ApplicationScoped
public class ProductCategoryRepository extends BaseRepository<ProductCategory> {
    // Creates a product category repository instance.
    public ProductCategoryRepository() {}

    // Creates a product category repository instance.
    public ProductCategoryRepository(EntityManager entityManager) { super(entityManager);}

    @Override
    // Returns the entity class managed by this repository.
    protected Class<ProductCategory> entityType() {
        return ProductCategory.class;
    }

    // Finds a category by its title.
    public Optional<ProductCategory> findByTitle(String title) {return findOneBy("title", title);}

    // Returns the direct child categories of the specified parent.
    public List<ProductCategory> findSubCategories(Long parentId) {
        return entityManager
                .createQuery("select pc from ProductCategory pc"
                        + " where pc.parentCategory.id = :parentId"
                        + " order by pc.id", ProductCategory.class)
                .setParameter("parentId", parentId)
                .getResultList();
    }

    // Counts direct child categories of the specified parent.
    public long countSubCategories(Long parentId) {
        return entityManager
                .createQuery("select count(pc) from ProductCategory pc"
                        + " where pc.parentCategory.id = :parentId", Long.class)
                .setParameter("parentId", parentId)
                .getSingleResult();
    }
}

