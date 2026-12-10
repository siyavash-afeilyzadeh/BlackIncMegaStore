package com.black.blackincmegastore.delivery.rest;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.delivery.dto.DeliveryDto;
import com.black.blackincmegastore.delivery.dto.DeliveryRequest;
import com.black.blackincmegastore.delivery.service.DeliveryService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/** Exposes delivery queries, CRUD operations, and lifecycle actions over HTTP. */
@RequestScoped
@Path("/deliveries")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DeliveryApi {
    // Application service that performs delivery operations.
    @Inject
    private DeliveryService service;

    /** Lists all deliveries, optionally limited to one courier. */
    @GET
    // Returns all entities in identifier order.
    public List<DeliveryDto> findAll(@QueryParam("courierId") @Positive Long courierId) {
        return courierId == null ? service.findAll() : service.findByCourier(courierId);
    }

    /** Returns a page of deliveries, optionally filtered by courier. */
    @GET
    @Path("/page")
    // Returns one page of entities with pagination metadata.
    public PageResult<DeliveryDto> findPage(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                           @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size,
                                           @QueryParam("courierId") @Positive Long courierId) {
        if (courierId != null) {
            return service.findByCourier(courierId, page, size);
        }
        return service.findAll(page, size);
    }

    /** Returns one delivery by its identifier. */
    @GET
    @Path("/{id}")
    // Finds an entity by its identifier.
    public DeliveryDto findById(@PathParam("id") @Positive Long id) {
        return service.findById(id).orElseThrow(() -> notFound(id));
    }

    /** Looks up a delivery using its tracking number. */
    @GET
    @Path("/tracking/{number}")
    // Looks up a delivery using its tracking number.
    public DeliveryDto track(@PathParam("number") @NotBlank String number) {
        return service.findByTrackingNumber(number).orElseThrow(() -> new NotFoundException("Tracking number not found"));
    }

    /** Creates a delivery and returns HTTP 201 with its representation. */
    @POST
    // Creates a resource from the validated request.
    public Response create(@NotNull @Valid DeliveryRequest request) {
        return Response.status(Response.Status.CREATED).entity(service.create(request)).build();
    }

    /** Replaces editable details for an existing delivery. */
    @PUT
    @Path("/{id}")
    // Merges entity changes into the persistence context.
    public DeliveryDto update(@PathParam("id") @Positive Long id, @NotNull @Valid DeliveryRequest request) {
        return service.update(id, request).orElseThrow(() -> notFound(id));
    }

    /** Deletes an eligible delivery and returns HTTP 204. */
    @DELETE
    @Path("/{id}")
    // Removes the specified entity.
    public Response delete(@PathParam("id") @Positive Long id) {
        service.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    /** Dispatches a delivery that is ready to be sent. */
    @POST
    @Path("/{id}/send")
    // Marks the delivery as sent and records its dispatch time.
    public DeliveryDto send(@PathParam("id") @Positive Long id) {
        return service.send(id);
    }

    /** Confirms receipt of a delivery that has already been sent. */
    @POST
    @Path("/{id}/confirm")
    // Confirms receipt of a dispatched delivery.
    public DeliveryDto confirm(@PathParam("id") @Positive Long id) {
        return service.confirmDelivery(id);
    }

    /** Creates the standard HTTP 404 exception for a missing delivery. */
    // Creates a not-found exception for the specified identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Delivery " + id + " not found");
    }
}
