package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.bank.BankDto;
import com.black.blackincmegastore.financials.dto.bank.BankRequest;
import com.black.blackincmegastore.financials.service.BankService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Exposes bank management endpoints.
 */


@RequestScoped
@Path("/banks")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BankApi {
    @Inject
    // The bank service dependency used by this component.
    private BankService bankService;

    @GET
    // Returns all registered banks.
    public List<BankDto> getBanks() {
        return bankService.findAll();
    }


    @GET
    @Path("/{id}")
    // Returns the bank with the requested identifier or responds with HTTP 404.
    public BankDto getBank(@PathParam("id") Long id) {
        return bankService.findById(id).orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a bank and returns HTTP 201 with its representation.
    public Response createBank(@NotNull @Valid BankRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(bankService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates a bank and returns its representation.
    public BankDto updateBank(@PathParam("id") Long id, @NotNull @Valid BankRequest request) {
        return bankService.update(id, request).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes a bank when it has no associated accounts.
    public Response deleteBank(@PathParam("id") Long id) {
        bankService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    // Creates an HTTP 404 exception for the missing financial resource.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Bank " + id + " not found");
    }
}
