package com.black.blackincmegastore.tickets.entity.enums;
/**
 * Defines the lifecycle states of a support ticket.
 */

public enum TicketStatus {
    OPEN, // Ticket has been created and is awaiting work.
    IN_PROGRESS, // A user or support agent has replied to the ticket.
    CLOSED // The ticket is closed and cannot receive more messages.
}
