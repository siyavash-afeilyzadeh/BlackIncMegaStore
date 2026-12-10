package com.black.blackincmegastore.attachments.dto;

import com.black.blackincmegastore.attachments.entity.enums.AttachmentOwnerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Contains the data required to create or update an attachment.
 */
public record AttachmentRequest(
        @NotNull AttachmentOwnerType ownerType, // Owning entity type
        @NotNull @Positive Long ownerId,         // Owning entity identifier
        @NotBlank @Size(max = 100) String title, // Display title
        @NotBlank @Size(max = 255) String fileName, // Original file name
        @Size(max = 500) String description,     // Optional description
        @Size(max = 500) String keywords         // Optional search keywords
) {
}
