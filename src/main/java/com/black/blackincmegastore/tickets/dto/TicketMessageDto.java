package com.black.blackincmegastore.tickets.dto;

import java.time.LocalDateTime;
/**
 * Exposes a ticket message and its sender details.
 */

public record TicketMessageDto (
        Long id, // Ticket or message identifier.
        LocalDateTime createdAt, // Time when the record was created.
        Long ticketId, // Identifier of the ticket containing this message.
        Long senderId, // Identifier of the message sender.
        String senderUsername, // Username of the message sender.
        String content // Message text.
) {
}
