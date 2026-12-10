package com.black.blackincmegastore.tickets.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.tickets.dto.TicketMessageDto;
import com.black.blackincmegastore.tickets.dto.TicketMessageRequest;
import com.black.blackincmegastore.tickets.entity.TicketMessage;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
/**
 * Maps ticket message entities and requests to response DTOs.
 */

@Mapper(config = MapStructConfig.class, builder = @Builder(disableBuilder = true))
public interface TicketMessageMapper extends BaseMapper<TicketMessage, TicketMessageDto, TicketMessageRequest> {

    @Mapping(source = "ticket.id", target = "ticketId")
    @Mapping(source = "sender.id", target = "senderId")
    @Mapping(source = "sender.username", target = "senderUsername")
    // Maps a message entity and its ticket and sender details to a response DTO.
    TicketMessageDto toDto(TicketMessage entity);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "ticket", ignore = true)
    @Mapping(target = "sender", ignore = true)
    // Maps request fields to a message; the service assigns its ticket and sender.
    TicketMessage toEntity(TicketMessageRequest request);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "ticket", ignore = true)
    @Mapping(target = "sender", ignore = true)
    // Copies editable request fields while leaving ticket and sender unchanged.
    void updateEntity(TicketMessageRequest request, @MappingTarget TicketMessage entity);
}
