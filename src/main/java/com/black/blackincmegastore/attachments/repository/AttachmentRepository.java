package com.black.blackincmegastore.attachments.repository;

import com.black.blackincmegastore.attachments.entity.Attachment;
import com.black.blackincmegastore.attachments.entity.enums.AttachmentOwnerType;
import com.black.blackincmegastore.core.repository.BaseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * Provides database access operations for attachment entities.
 */
@ApplicationScoped
public class AttachmentRepository extends BaseRepository<Attachment> {

    /**
     * Creates an attachment repository instance.
     */
    // Creates the repository for container-managed persistence.
    public AttachmentRepository() {
    }

    /**
     * Creates a repository with the specified EntityManager.
     *
     * @param entityManager the persistence context
     */
    // Creates a repository with the supplied persistence context.
    public AttachmentRepository(EntityManager entityManager) {
        super(entityManager);
    }

    /**
     * Returns the entity type managed by this repository.
     */
    @Override
    // Returns the entity class managed by this repository.
    protected Class<Attachment> entityType() {
        return Attachment.class;
    }

    /**
     * Finds all attachments belonging to the specified owner.
     *
     * @param ownerType the owning entity type
     * @param ownerId   the owning entity identifier
     * @return matching attachments
     */
    // Returns attachments belonging to the specified owner.
    public List<Attachment> findByOwner(AttachmentOwnerType ownerType, Long ownerId) {
        return entityManager
                .createQuery("select a from Attachment a"
                        + " where a.ownerType = :ownerType and a.ownerId = :ownerId"
                        + " order by a.id", Attachment.class)
                .setParameter("ownerType", ownerType)
                .setParameter("ownerId", ownerId)
                .getResultList();
    }

    /**
     * Finds an attachment by its owner and original file name.
     *
     * @param ownerType the owning entity type
     * @param ownerId   the owning entity identifier
     * @param fileName  the original file name
     * @return the matching attachment, if found
     */
    // Finds an attachment by owner and original file name.
    public Optional<Attachment> findByOwnerAndFileName(AttachmentOwnerType ownerType, Long ownerId, String fileName) {
        return entityManager
                .createQuery("select a from Attachment a"
                        + " where a.ownerType = :ownerType and a.ownerId = :ownerId"
                        + " and a.fileName = :fileName", Attachment.class)
                .setParameter("ownerType", ownerType)
                .setParameter("ownerId", ownerId)
                .setParameter("fileName", fileName)
                .getResultStream()
                .findFirst();
    }
}
