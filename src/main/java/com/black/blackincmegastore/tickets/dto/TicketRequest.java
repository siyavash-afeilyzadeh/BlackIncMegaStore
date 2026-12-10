package com.black.blackincmegastore.tickets.dto;

import com.black.blackincmegastore.tickets.entity.enums.TicketStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
/**
 * Carries validated data for creating or updating a ticket.
 */

public record TicketRequest(

        @NotBlank @Size(max = 150) String subject, // Subject describing the support request.
        @NotNull Long userId // Identifier of the user who owns the ticket.

) {
}
