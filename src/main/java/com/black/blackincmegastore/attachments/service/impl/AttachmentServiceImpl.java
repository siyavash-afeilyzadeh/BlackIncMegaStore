package com.black.blackincmegastore.attachments.service.impl;

import com.black.blackincmegastore.attachments.dto.AttachmentContent;
import com.black.blackincmegastore.attachments.dto.AttachmentDto;
import com.black.blackincmegastore.attachments.dto.AttachmentRequest;
import com.black.blackincmegastore.attachments.entity.Attachment;
import com.black.blackincmegastore.attachments.entity.enums.AttachmentOwnerType;
import com.black.blackincmegastore.attachments.exception.DuplicateFileNameException;
import com.black.blackincmegastore.attachments.mapper.AttachmentMapper;
import com.black.blackincmegastore.attachments.repository.AttachmentRepository;
import com.black.blackincmegastore.attachments.service.AttachmentService;
import com.black.blackincmegastore.attachments.storage.FileStorage;
import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
 * Implements attachment management and file storage operations.
 */
@ApplicationScoped
@Loggable
public class AttachmentServiceImpl implements AttachmentService {

    // Repository used to persist and query attachments.
    @Inject
    private AttachmentRepository repository;

    // Mapper used to convert attachments to and from DTOs.
    @Inject
    private AttachmentMapper mapper;

    // Component that stores and opens attachment files.
    @Inject
    private FileStorage fileStorage;

    /**
     * Creates an attachment after checking file name uniqueness.
     *
     * @param request attachment creation data
     * @return created attachment
     */
    @Transactional
    @Override
    // Creates a resource from the validated request.
    public AttachmentDto create(AttachmentRequest request) {
        checkFileNameIsFree(request, null);
        Attachment attachment = mapper.toEntity(request);
        return mapper.toDto(repository.save(attachment));
    }

    /**
     * Finds an attachment by its identifier.
     *
     * @param id attachment identifier
     * @return attachment details, if found
     */
    @Override
    // Finds an entity by its identifier.
    public Optional<AttachmentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    /**
     * Returns all attachments.
     */
    @Override
    // Returns all entities in identifier order.
    public List<AttachmentDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    /**
     * Returns attachments using pagination.
     *
     * @param page zero-based page index
     * @param size page size
     * @return paginated attachment results
     */
    @Override
    // Returns all entities in identifier order.
    public PageResult<AttachmentDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    /**
     * Finds all attachments belonging to the specified owner.
     *
     * @param ownerType owning entity type
     * @param ownerId   owning entity identifier
     * @return matching attachments
     */
    @Override
    // Returns attachments belonging to the specified owner.
    public List<AttachmentDto> findByOwner(AttachmentOwnerType ownerType, Long ownerId) {
        return mapper.toDtoList(repository.findByOwner(ownerType, ownerId));
    }

    /**
     * Updates an attachment after checking file name uniqueness.
     *
     * @param id      attachment identifier
     * @param request updated attachment data
     * @return updated attachment, if found
     */
    @Transactional
    @Override
    // Merges entity changes into the persistence context.
    public Optional<AttachmentDto> update(Long id, AttachmentRequest request) {
        return repository.findById(id)
                .map(attachment -> {
                    checkFileNameIsFree(request, id);
                    mapper.updateEntity(request, attachment);
                    return mapper.toDto(attachment);
                });
    }

    /**
     * Soft-deletes an attachment record through the entity's configured
     * deletion mapping.
     *
     * @param id attachment identifier
     * @return deleted attachment details, if found
     */
    @Transactional
    @Override
    // Deletes a resource by its identifier.
    public Optional<AttachmentDto> deleteById(Long id) {
        return repository.findById(id)
                .map(attachment -> {
                    repository.delete(attachment);
                    return mapper.toDto(attachment);
                });
    }

    /**
     * Stores file content and updates its metadata.
     *
     * @param id          attachment identifier
     * @param content     uploaded file stream
     * @param contentType uploaded file MIME type
     * @return updated attachment, if found
     */
    @Transactional
    @Override
    // Stores file content for the specified attachment.
    public Optional<AttachmentDto> uploadContent(Long id, InputStream content, String contentType) {
        return repository.findById(id)
                .map(attachment -> {
                    FileStorage.StoredFile file = fileStorage.save(content);
                    attachment.setStoredName(file.name());
                    attachment.setFileSize(file.size());
                    attachment.setContentType(contentType);
                    return mapper.toDto(attachment);
                });
    }

    /**
     * Retrieves the stored content of an attachment.
     *
     * @param id attachment identifier
     * @return attachment content, if available
     */
    @Override
    // Finds the stored content for an attachment.
    public Optional<AttachmentContent> findContent(Long id) {
        return repository.findById(id)
                .filter(attachment -> attachment.getStoredName() != null)
                .map(attachment -> new AttachmentContent(
                        attachment.getFileName(),
                        attachment.getContentType(),
                        attachment.getFileSize(),
                        fileStorage.open(attachment.getStoredName())));
    }

    // Checks whether the file name is already used by another attachment of the same owner.
    private void checkFileNameIsFree(AttachmentRequest request, Long currentId) {
        repository.findByOwnerAndFileName(request.ownerType(), request.ownerId(), request.fileName())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateFileNameException(request.fileName());
                });
    }
}
