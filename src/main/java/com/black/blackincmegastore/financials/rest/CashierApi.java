package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.cashier.CashierDto;
import com.black.blackincmegastore.financials.dto.cashier.CashierRequest;
import com.black.blackincmegastore.financials.service.CashierService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Exposes cashier cashbox management endpoints.
 */


@RequestScoped
@Path("/cashiers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CashierApi {
    @Inject
    // The cashier service dependency used by this component.
    private CashierService cashierService;

    @GET
    // Returns all cashier cashboxes.
    public List<CashierDto> getCashiers() {
        return cashierService.findAll();
    }

    @GET
    @Path("/{id}")
    // Returns the cashier with the requested identifier or responds with HTTP 404.
    public CashierDto getCashier(@PathParam("id") Long id) {
        return cashierService.findById(id).orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a cashier and records a positive opening balance as a deposit.
    public Response createCashier(@NotNull @Valid CashierRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(cashierService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates cashier identity details.
    public CashierDto updateCashier(@PathParam("id") Long id, @NotNull @Valid CashierRequest request) {
        return cashierService.update(id, request).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes a cashier only when its balance is zero and no active payment uses it.
    public Response deleteCashier(@PathParam("id") Long id) {
        cashierService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    // Creates an HTTP 404 exception for the missing financial resource.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Cashier " + id + " not found");
    }
}
