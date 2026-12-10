
package com.black.blackincmegastore.tickets.rest;

import com.black.blackincmegastore.tickets.dto.TicketMessageDto;
import com.black.blackincmegastore.tickets.dto.TicketMessageRequest;
import com.black.blackincmegastore.tickets.service.TicketMessageService;
import com.black.blackincmegastore.tickets.service.TicketService;
import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
/**
 * Exposes HTTP endpoints for listing and adding ticket messages.
 */

@RequestScoped
@Path("/tickets/{ticketId}/messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TicketMessageApi {

    // Service used to retrieve and create ticket messages.
    @Inject
    private TicketMessageService ticketMessageService;

    // Service used to retrieve and manage tickets.
    @Inject
    private TicketService ticketService;

    @GET
    @PermitAll
    // Returns messages belonging to the specified ticket.
    public List<TicketMessageDto> getMessages(
            @PathParam("ticketId") Long ticketId
    ) {
        ticketService.findById(ticketId)
                .orElseThrow(() -> notFound(ticketId));

        return ticketMessageService.findByTicket(ticketId);
    }

    @POST
    // Adds a message to the specified ticket.
    public Response addMessage(
            @PathParam("ticketId") Long ticketId,
            @NotNull @Valid TicketMessageRequest request
    ) {
        TicketMessageDto createdMessage = ticketMessageService
                .addMessage(ticketId, request)
                .orElseThrow(() -> notFound(ticketId));

        return Response.status(Response.Status.CREATED)
                .entity(createdMessage)
                .build();
    }

    // Creates a not-found exception for the specified ticket identifier.
    private NotFoundException notFound(Long ticketId) {
        return new NotFoundException(
                "Ticket with ID " + ticketId + " not found"
        );
    }
}
