package com.black.blackincmegastore.attachments.mapper;

import com.black.blackincmegastore.attachments.dto.AttachmentDto;
import com.black.blackincmegastore.attachments.dto.AttachmentRequest;
import com.black.blackincmegastore.attachments.entity.Attachment;
import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import org.mapstruct.Mapper;

/**
 * Maps attachment entities and their corresponding DTOs.
 */
@Mapper(config = MapStructConfig.class)
public interface AttachmentMapper extends BaseMapper<Attachment, AttachmentDto, AttachmentRequest> {
}
