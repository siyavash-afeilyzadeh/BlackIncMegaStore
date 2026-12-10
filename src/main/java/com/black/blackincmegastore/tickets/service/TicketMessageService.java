package com.black.blackincmegastore.tickets.service;

import com.black.blackincmegastore.tickets.dto.TicketMessageDto;
import com.black.blackincmegastore.tickets.dto.TicketMessageRequest;

import java.util.List;
import java.util.Optional;
/**
 * Defines business operations for ticket messages.
 */

public interface TicketMessageService {

    // Returns messages belonging to the specified ticket in ID order.
    List<TicketMessageDto> findByTicket(Long ticketId);

    // Adds a message to the specified ticket.
    Optional<TicketMessageDto> addMessage(Long ticketId, TicketMessageRequest request);
}
