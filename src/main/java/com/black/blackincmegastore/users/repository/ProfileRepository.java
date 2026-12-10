package com.black.blackincmegastore.users.repository;


import com.black.blackincmegastore.core.repository.BaseRepository;
import com.black.blackincmegastore.users.entity.Profile;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.Optional;

/**
 * Provides persistence queries for user profiles.
 */
@ApplicationScoped
public class ProfileRepository extends BaseRepository<Profile> {
    // Creates a profile repository instance.
    public ProfileRepository() {
    }

    // Creates a profile repository instance.
    public ProfileRepository(EntityManager entityManager) {
        super(entityManager);
    }

    @Override
    // Returns the entity class managed by this repository.
    protected Class<Profile> entityType() {
        return Profile.class;
    }

    // Finds a profile by its owning user identifier.
    public Optional<Profile> findByUser(Long userId) {
        return entityManager
                .createQuery("select p from Profile p"
                        + " where p.user.id= :userId", Profile.class)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst();
    }

}
