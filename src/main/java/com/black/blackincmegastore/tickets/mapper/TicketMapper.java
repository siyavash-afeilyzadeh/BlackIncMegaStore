package com.black.blackincmegastore.tickets.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.tickets.dto.TicketDto;
import com.black.blackincmegastore.tickets.dto.TicketRequest;
import com.black.blackincmegastore.tickets.entity.Ticket;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
/**
 * Maps ticket entities and requests to ticket response DTOs.
 */

@Mapper(config = MapStructConfig.class, builder = @Builder(disableBuilder = true))
public interface TicketMapper extends BaseMapper<Ticket, TicketDto, TicketRequest> {

    @Mapping(source = "user.id", target = "userID")
    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "status", target = "ticketStatus")
    // Maps a ticket entity, including its owner and status, to a response DTO.
    TicketDto toDto(Ticket entity);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    // Maps request fields to a new ticket; the service assigns its owner and status.
    Ticket toEntity(TicketRequest request);

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "status", ignore = true)
    // Copies editable request fields while leaving owner and status unchanged.
    void updateEntity(TicketRequest request, @MappingTarget Ticket entity);
}
