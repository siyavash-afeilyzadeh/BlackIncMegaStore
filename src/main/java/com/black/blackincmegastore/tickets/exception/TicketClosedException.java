package com.black.blackincmegastore.tickets.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when an operation attempts to modify a closed ticket.
 */

public class TicketClosedException extends BusinessException {
    // Creates an exception for the specified closed ticket.
    public TicketClosedException(Long ticketId) {
        super("Ticket with id " + ticketId + " is closed");
    }
}
