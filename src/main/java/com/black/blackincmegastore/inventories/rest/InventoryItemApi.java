package com.black.blackincmegastore.inventories.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.inventories.dto.InventoryItemDto;
import com.black.blackincmegastore.inventories.dto.InventoryItemRequest;
import com.black.blackincmegastore.inventories.service.InventoryItemService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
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
 * Exposes inventory item operations and low-stock queries through the REST API.
 */
@RequestScoped
@Path("/inventory-items")
@RolesAllowed("admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventoryItemApi {

    @Inject
    // Handles stock item queries for this resource.
    private InventoryItemService inventoryItemService;


    @GET
    @PermitAll
    // Verifies the inventory exists, then returns its stock items.
    public List<InventoryItemDto> getInventoryItems() {
        return inventoryItemService.findAll();
    }


    @GET
    @Path("/low-stock")
    @PermitAll
    // Returns stock entries whose quantity is below their minimum threshold.
    public List<InventoryItemDto> getLowStock() {
        return inventoryItemService.findLowStock();
    }


    @GET
    @Path("/page")
    @PermitAll
    // Returns the get inventory items page result.
    public PageResult<InventoryItemDto> getInventoryItemsPage(
            @QueryParam("page")
            @DefaultValue("0")
            @Min(0) int page,

            @QueryParam("size")
            @DefaultValue("10")
            @Min(1)
            @Max(100) int size) {

        return inventoryItemService.findAll(page, size);
    }


    @GET
    @Path("/{id}")
    @PermitAll
    // Returns the stock entry with the requested identifier or responds with HTTP 404.
    public InventoryItemDto getInventoryItem(
            @PathParam("id") Long id) {

        return inventoryItemService.findById(id)
                .orElseThrow(() -> notFound(id));
    }


    @POST
    // Creates a zero-quantity stock entry and returns HTTP 201.
    public Response createInventoryItem(
            @NotNull @Valid InventoryItemRequest request) {

        return Response
                .status(Response.Status.CREATED)
                .entity(inventoryItemService.create(request))
                .build();
    }


    @PUT
    @Path("/{id}")
    // Updates stock metadata without changing its inventory, product, or quantity.
    public InventoryItemDto updateInventoryItem(
            @PathParam("id") Long id,
            @NotNull @Valid InventoryItemRequest request) {

        return inventoryItemService.update(id, request)
                .orElseThrow(() -> notFound(id));
    }


    @DELETE
    @Path("/{id}")
    // Deletes a stock entry only when it has zero quantity and no ledger history.
    public Response deleteInventoryItem(
            @PathParam("id") Long id) {

        inventoryItemService.deleteById(id)
                .orElseThrow(() -> notFound(id));

        return Response.noContent().build();
    }


    // Creates the HTTP 404 exception used when an inventory is missing.
    private NotFoundException notFound(Long id) {
        return new NotFoundException(
                "Inventory item " + id + " not found");
    }
}
