package com.black.blackincmegastore.tickets.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.tickets.dto.TicketDto;
import com.black.blackincmegastore.tickets.dto.TicketRequest;

import java.util.List;
import java.util.Optional;
/**
 * Defines business operations for tickets.
 */

public interface TicketService extends BaseService<TicketRequest, TicketDto>{

    // Returns tickets opened by the specified user.
    List<TicketDto> findByUser(Long userId);

    // Closes an open ticket.
    Optional<TicketDto> close(Long id);
}
