package com.black.blackincmegastore.products.repository;

import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.products.entity.Product;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;
/**
 * Provides persistence queries for products.
 */

@ApplicationScoped
public class ProductRepository extends BaseRepository<Product> {
    // Creates a product repository instance.
    public ProductRepository() {}

    // Creates a product repository instance.
    public ProductRepository(EntityManager entityManager) {super(entityManager);}

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Product> entityType() {return Product.class;}

    // Finds a product by its name.
    public Optional<Product> findByName(String name) {return findOneBy("name", name);}

    // Returns products assigned to the specified category.
    public List<Product> findByCategory(Long categoryId) {
        return entityManager
                .createQuery("select p from Product p"
                        + " where p.productCategory.id = :categoryId"
                        + " order by p.id", Product.class)
                .setParameter("categoryId", categoryId)
                .getResultList();
    }

    // Counts products assigned to the specified category.
    public long countByCategory(Long categoryId) {
        return entityManager
                .createQuery("select count(p) from Product p"
                        + " where p.productCategory.id = :categoryId", Long.class)
                .setParameter("categoryId", categoryId)
                .getSingleResult();
    }
}
