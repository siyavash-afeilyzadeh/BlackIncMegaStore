package com.black.blackincmegastore.delivery.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.delivery.dto.CourierDto;
import com.black.blackincmegastore.delivery.dto.CourierRequest;
import com.black.blackincmegastore.delivery.service.CourierService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/** Exposes courier listing and CRUD operations over HTTP. */
@RequestScoped
@Path("/couriers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CourierApi {
    // Application service that performs courier operations.
    @Inject
    private CourierService service;

    /** Lists all active couriers. */
    @GET
    // Returns all entities in identifier order.
    public List<CourierDto> findAll() {
        return service.findAll();
    }

    /** Returns a page of active couriers. */
    @GET
    @Path("/page")
    // Returns one page of entities with pagination metadata.
    public PageResult<CourierDto> findPage(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                          @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size) {
        return service.findAll(page, size);
    }

    /** Returns one courier by its identifier. */
    @GET
    @Path("/{id}")
    // Finds an entity by its identifier.
    public CourierDto findById(@PathParam("id") @Positive Long id) {
        return service.findById(id).orElseThrow(() -> notFound(id));
    }

    /** Creates a courier and returns HTTP 201 with its representation. */
    @POST
    // Creates a resource from the validated request.
    public Response create(@NotNull @Valid CourierRequest request) {
        return Response.status(Response.Status.CREATED).entity(service.create(request)).build();
    }

    /** Updates an existing courier. */
    @PUT
    @Path("/{id}")
    // Merges entity changes into the persistence context.
    public CourierDto update(@PathParam("id") @Positive Long id, @NotNull @Valid CourierRequest request) {
        return service.update(id, request).orElseThrow(() -> notFound(id));
    }

    /** Deletes an existing courier and returns HTTP 204. */
    @DELETE
    @Path("/{id}")
    // Removes the specified entity.
    public Response delete(@PathParam("id") @Positive Long id) {
        service.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    /** Creates the standard HTTP 404 exception for a missing courier. */
    // Creates a not-found exception for the specified identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Courier " + id + " not found");
    }
}
