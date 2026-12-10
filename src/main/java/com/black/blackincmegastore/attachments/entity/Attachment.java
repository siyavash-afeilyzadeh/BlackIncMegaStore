package com.black.blackincmegastore.attachments.entity;

import com.black.blackincmegastore.attachments.entity.enums.AttachmentOwnerType;
import com.black.blackincmegastore.core.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/**
 * Represents an attachment and its associated metadata.
 */
@Entity
@Table(name = "attachments", indexes = @Index(columnList = "ownerType, ownerId"))
@SQLDelete(sql = "update attachments set deleted=true, deleted_at=current_timestamp where id=? and version=?")
@SQLRestriction("deleted = false")

@NoArgsConstructor
@Getter
@Setter
@SuperBuilder

public class Attachment extends BaseEntity {

    // Type of entity that owns this attachment.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AttachmentOwnerType ownerType;

    // Identifier of the entity that owns this attachment.
    @Column(nullable = false)
    private Long ownerId;

    // Human-readable attachment title.
    @Column(nullable = false, length = 100)
    private String title;

    // Original name of the uploaded file.
    @Column(nullable = false)
    private String fileName;

    // Optional description of the attachment.
    @Column(length = 500)
    private String description;

    // Optional keywords used to find the attachment.
    @Column(length = 500)
    private String keywords;

    // MIME type of the stored file.
    @Column(length = 100)
    private String contentType;

    // Size of the stored file in bytes.
    private Long fileSize;

    // Generated name used to locate the file in storage.
    @Column(length = 100)
    private String storedName;
}
