package com.black.blackincmegastore.attachments.service;

import com.black.blackincmegastore.attachments.dto.AttachmentContent;
import com.black.blackincmegastore.attachments.dto.AttachmentDto;
import com.black.blackincmegastore.attachments.dto.AttachmentRequest;
import com.black.blackincmegastore.attachments.entity.enums.AttachmentOwnerType;
import com.black.blackincmegastore.core.service.BaseService;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

/**
 * Defines business operations for managing attachments and their content.
 */
public interface AttachmentService extends BaseService<AttachmentRequest, AttachmentDto> {

    /**
     * Finds attachments belonging to a specific owner.
     *
     * @param ownerType owning entity type
     * @param ownerId   owning entity identifier
     * @return matching attachments
     */
    List<AttachmentDto> findByOwner(AttachmentOwnerType ownerType, Long ownerId);

    /**
     * Uploads file content for an existing attachment.
     *
     * @param id          attachment identifier
     * @param content     uploaded file stream
     * @param contentType uploaded file MIME type
     * @return updated attachment, if found
     */
    Optional<AttachmentDto> uploadContent(Long id, InputStream content, String contentType);

    /**
     * Retrieves the stored content of an attachment.
     *
     * @param id attachment identifier
     * @return attachment content, if available
     */
    Optional<AttachmentContent> findContent(Long id);
}
