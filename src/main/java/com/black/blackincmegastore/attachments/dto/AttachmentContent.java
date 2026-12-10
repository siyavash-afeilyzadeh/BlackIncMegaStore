package com.black.blackincmegastore.attachments.dto;

import java.io.InputStream;

/**
 * Represents the content and metadata of an attachment file.
 */
public record AttachmentContent(
        String fileName,       // Original file name
        String contentType,    // MIME type
        Long fileSize,         // File size in bytes
        InputStream data       // File content stream
) {
}
