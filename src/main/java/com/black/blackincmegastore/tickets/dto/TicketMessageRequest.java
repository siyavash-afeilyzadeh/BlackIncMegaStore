package com.black.blackincmegastore.tickets.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
/**
 * Carries validated data for a message added to a ticket.
 */

public record TicketMessageRequest(

        @NotNull Long senderId, // Identifier of the message sender.
        @NotBlank @Size(max = 2000) String content // Text content of the ticket message.
) {
}
