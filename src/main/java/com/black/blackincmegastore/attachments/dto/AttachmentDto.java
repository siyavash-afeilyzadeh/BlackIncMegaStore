package com.black.blackincmegastore.attachments.dto;

import com.black.blackincmegastore.attachments.entity.enums.AttachmentOwnerType;

/**
 * Represents attachment information exposed through the API.
 */
public record AttachmentDto(
        Long id,                       // Attachment identifier
        AttachmentOwnerType ownerType, // Type of owning entity
        Long ownerId,                   // Owning entity identifier
        String title,                   // Display title
        String fileName,                // Original file name
        String description,             // Attachment description
        String keywords,                // Search keywords
        String contentType,             // MIME type
        Long fileSize                   // File size in bytes
) {
}
