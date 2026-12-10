package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.transaction.*;
import com.black.blackincmegastore.financials.service.TransactionService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@RequestScoped
@Path("/cashiers/{cashierId}/transactions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CashboxTransactionApi {
    @Inject TransactionService service;

    @GET
    public List<TransactionDto> findAll(@PathParam("cashierId") Long id) {
        return service.findByCashbox(id);
    }

    @POST
    public Response create(@PathParam("cashierId") Long id, @NotNull @Valid TransactionRequest request) {
        return Response.status(Response.Status.CREATED).entity(service.registerCashbox(id, request)
                .orElseThrow(() -> new NotFoundException("Cashbox not found"))).build();
    }
}
