
package com.black.blackincmegastore.tickets.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.tickets.dto.TicketDto;
import com.black.blackincmegastore.tickets.dto.TicketRequest;
import com.black.blackincmegastore.tickets.service.TicketService;
import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
/**
 * Exposes HTTP endpoints for ticket management and lifecycle actions.
 */

@RequestScoped
@Path("/tickets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TicketApi {

    // Service used to retrieve and manage tickets.
    @Inject
    private TicketService ticketService;

    @GET
    @PermitAll
    // Returns all tickets, optionally filtered by user.
    public List<TicketDto> getTickets(
            @QueryParam("userId") Long userId
    ) {
        if (userId != null) {
            return ticketService.findByUser(userId);
        }

        return ticketService.findAll();
    }

    @GET
    @Path("/page")
    @PermitAll
    // Returns a page of tickets.
    public PageResult<TicketDto> getTicketsPage(
            @QueryParam("page")
            @DefaultValue("0")
            @Min(0)
            int page,

            @QueryParam("size")
            @DefaultValue("10")
            @Min(1)
            @Max(100)
            int size
    ) {
        return ticketService.findAll(page, size);
    }

    @GET
    @Path("/{id}")
    @PermitAll
    // Returns a ticket by its identifier.
    public TicketDto getTicket(
            @PathParam("id") Long id
    ) {
        return ticketService.findById(id)
                .orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a ticket from the validated request.
    public Response createTicket(
            @NotNull @Valid TicketRequest request
    ) {
        TicketDto createdTicket = ticketService.create(request);

        return Response.status(Response.Status.CREATED)
                .entity(createdTicket)
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates the ticket with the specified identifier.
    public TicketDto updateTicket(
            @PathParam("id") Long id,
            @NotNull @Valid TicketRequest request
    ) {
        return ticketService.update(id, request)
                .orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Soft-deletes the ticket with the specified identifier.
    public Response deleteTicket(
            @PathParam("id") Long id
    ) {
        ticketService.deleteById(id)
                .orElseThrow(() -> notFound(id));

        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/close")
    // Closes the ticket with the specified identifier.
    public TicketDto closeTicket(
            @PathParam("id") Long id
    ) {
        return ticketService.close(id)
                .orElseThrow(() -> notFound(id));
    }

    // Creates a not-found exception for the specified ticket identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException(
                "Ticket with ID " + id + " not found"
        );
    }
}
