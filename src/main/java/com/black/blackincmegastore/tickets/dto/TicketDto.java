package com.black.blackincmegastore.tickets.dto;

import com.black.blackincmegastore.tickets.entity.enums.TicketStatus;

import java.time.LocalDateTime;
/**
 * Exposes ticket details returned to API clients.
 */

public record TicketDto(
        Long id, // Ticket or message identifier.
        LocalDateTime createdAt, // Time when the record was created.
        LocalDateTime updatedAt, // Time when the ticket was last updated.
        String subject, // Ticket subject.
        String username, // Username of the ticket owner.
        Long userID, // Identifier of the ticket owner.
        TicketStatus ticketStatus // Current ticket status.
) {
}
