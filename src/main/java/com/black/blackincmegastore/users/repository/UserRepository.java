package com.black.blackincmegastore.users.repository;


import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.users.entity.User;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;


/**
 * Provides persistence queries for user accounts.
 */
@ApplicationScoped
public class UserRepository extends BaseRepository<User> {
    // Creates a user repository instance.
    public UserRepository() {
    }

    // Creates a user repository instance.
    public UserRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<User> entityType() {
        return User.class;
    }

    // Finds a user by its username.
    public Optional<User> findByUsername(String username) {
        return entityManager
                .createQuery( "select u from User u"
                                + " where u.username= :username" ,User.class)
                .setParameter("username",username)
                .getResultStream()
                .findFirst();
    }

    // Counts users assigned to the specified role.
    public long countByRole(Long roleId){
        return entityManager
                .createQuery("select count(u)"
                        + " from User u"
                        + " join u.roles r"
                        + " where r.id= :roleId", Long.class)
                .setParameter("roleId",roleId)
                .getSingleResult();

    }
}
