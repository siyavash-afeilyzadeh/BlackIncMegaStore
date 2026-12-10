package com.black.blackincmegastore.inventories.rest;

import com.black.blackincmegastore.inventories.dto.InventoryTransactionDto;
import com.black.blackincmegastore.inventories.dto.InventoryTransactionRequest;
import com.black.blackincmegastore.inventories.service.InventoryTransactionService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Exposes inventory transaction history and registration through the REST API.
 */
@RequestScoped
@Path("/inventory-items/{itemId}/transactions")
@RolesAllowed("admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventoryTransactionApi {

    @Inject
    // Handles transaction history and stock movement registration.
    private InventoryTransactionService inventoryTransactionService;


    @GET
    @PermitAll
    // Returns the ledger history for the requested stock item.
    public List<InventoryTransactionDto> getTransactions(
            @PathParam("itemId") Long itemId) {

        return inventoryTransactionService.findByItem(itemId);
    }


    @POST
    // Applies the requested stock movement and records it in the ledger.
    public Response registerTransaction(
            @PathParam("itemId") Long itemId,
            @NotNull @Valid InventoryTransactionRequest request) {

        return Response
                .status(Response.Status.CREATED)
                .entity(
                        inventoryTransactionService
                                .register(itemId, request)
                                .orElseThrow(() ->
                                        notFound(itemId))
                )
                .build();
    }


    // Creates the HTTP 404 exception used when an inventory is missing.
    private NotFoundException notFound(Long itemId) {
        return new NotFoundException(
                "Inventory item " + itemId + " not found");
    }
}
