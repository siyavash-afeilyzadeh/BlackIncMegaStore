package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.transaction.TransactionDto;
import com.black.blackincmegastore.financials.dto.transaction.TransactionRequest;
import com.black.blackincmegastore.financials.service.TransactionService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Exposes ledger endpoints for a bank account.
 */


@RequestScoped
@Path("/bankaccounts/{bankAccountId}/transactions")

@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransactionApi {
    @Inject
    // The transaction service dependency used by this component.
    private TransactionService transactionService;

    @GET
    // Returns transaction history for the selected bank account or cashbox.
    public List<TransactionDto> getTransactions(@PathParam("bankAccountId") Long bankAccountId) {
        return transactionService.findByBankAccount(bankAccountId);
    }

    @POST
    // Registers and posts a transaction for the selected account or cashbox.
    public Response registerTransaction(@PathParam("bankAccountId") Long bankAccountId,
                                        @NotNull @Valid TransactionRequest request) {
        TransactionDto transaction = transactionService.register(bankAccountId, request)
                .orElseThrow(() -> new NotFoundException("Bank account " + bankAccountId + " not found"));
        return Response
                .status(Response.Status.CREATED)
                .entity(transaction)
                .build();
    }
}
