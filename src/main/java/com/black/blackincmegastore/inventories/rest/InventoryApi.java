
package com.black.blackincmegastore.inventories.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.inventories.dto.InventoryDto;
import com.black.blackincmegastore.inventories.dto.InventoryItemDto;
import com.black.blackincmegastore.inventories.dto.InventoryRequest;
import com.black.blackincmegastore.inventories.service.InventoryItemService;
import com.black.blackincmegastore.inventories.service.InventoryService;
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
 * Exposes inventory location operations through the REST API.
 */
@RequestScoped
@Path("/inventories")
@RolesAllowed("admin")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventoryApi {

    @Inject
    // Handles inventory location operations for this resource.
    private InventoryService inventoryService;

    @Inject
    // Handles stock item queries for this resource.
    private InventoryItemService inventoryItemService;

    @GET
    @PermitAll
    // Returns all inventories without pagination.
    public List<InventoryDto> getInventories() {
        return inventoryService.findAll();
    }

    @GET
    @Path("/page")
    @PermitAll
    // Returns one page of inventories using the requested page and size.
    public PageResult<InventoryDto> getInventoriesPage(
            @QueryParam("page")
            @DefaultValue("0")
            @Min(0) int page,

            @QueryParam("size")
            @DefaultValue("10")
            @Min(1)
            @Max(100) int size
    ) {

        return inventoryService.findAll(page, size);
    }

    @GET
    @Path("/{id}")
    @PermitAll
    // Returns the inventory with the requested identifier or responds with HTTP 404.
    public InventoryDto getInventory(@PathParam("id") Long id) {

        return inventoryService.findById(id)
                .orElseThrow(() -> notFound(id));
    }

    @GET
    @Path("/{id}/items")
    @PermitAll
    // Verifies the inventory exists, then returns its stock items.
    public List<InventoryItemDto> getInventoryItems(
            @PathParam("id") Long id
    ) {

        inventoryService.findById(id)
                .orElseThrow(() -> notFound(id));

        return inventoryItemService.findByInventory(id);
    }

    @POST
    // Creates an inventory and returns HTTP 201 with its representation.
    public Response createInventory(
            @NotNull @Valid InventoryRequest request
    ) {

        return Response
                .status(Response.Status.CREATED)
                .entity(inventoryService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates the inventory name and location.
    public InventoryDto updateInventory(
            @PathParam("id") Long id,
            @NotNull @Valid InventoryRequest request
    ) {

        return inventoryService.update(id, request)
                .orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Deletes the inventory when it contains no stock items.
    public Response deleteInventory(
            @PathParam("id") Long id
    ) {

        inventoryService.deleteById(id)
                .orElseThrow(() -> notFound(id));

        return Response.noContent().build();
    }

    // Creates the HTTP 404 exception used when an inventory is missing.
    private NotFoundException notFound(Long id) {
        return new NotFoundException(
                "Inventory " + id + " not found"
        );
    }
}
