package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountDto;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountRequest;
import com.black.blackincmegastore.financials.service.BankAccountService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Exposes bank account management endpoints.
 */


@RequestScoped
@Path("/bankaccounts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BankAccountApi {
    @Inject
    // The bank account service dependency used by this component.
    private BankAccountService bankAccountService;


    @GET
    // Returns all bank accounts or filters by the supplied bank identifier.
    public List<BankAccountDto> getBankAccounts(@QueryParam("bankId") Long bankId) {
        if (bankId == null) {
            return bankAccountService.findAll();
        }
        return bankAccountService.findByBank(bankId);
    }

    @GET
    @Path("/{id}")
    // Returns the account with the requested identifier or responds with HTTP 404.
    public BankAccountDto getBankAccount(@PathParam("id") Long id) {
        return bankAccountService.findById(id).orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates a bank account and returns HTTP 201 with its representation.
    public Response createBankAccount(@NotNull @Valid BankAccountRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(bankAccountService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates the bank account details.
    public Response updateBankAccount(@PathParam("id") Long id, @NotNull @Valid BankAccountRequest request) {
        return Response
                .status(Response.Status.OK)
                .entity(bankAccountService.update(id, request).orElseThrow(() -> notFound(id)))
                .build();
    }

    @DELETE
    @Path("/{id}")
    // Deletes an account only when its balance is zero and no active payment uses it.
    public Response deleteBankAccount(@PathParam("id") Long id) {
        bankAccountService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    // Creates an HTTP 404 exception for the missing financial resource.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Bank account " + id + " not found");
    }
}
