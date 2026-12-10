package com.black.blackincmegastore.orders.rest;


import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.orders.dto.OrderDto;
import com.black.blackincmegastore.orders.dto.OrderRequest;
import com.black.blackincmegastore.orders.service.OrderService;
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
 * Exposes HTTP endpoints for order queries, updates, and status actions.
 */

@RequestScoped
@Path("/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderApi {
    // Service used to execute order operations.
    @Inject
    private OrderService orderService;

    @GET
    // Returns all orders.
    public List<OrderDto> getOrders() {
        return orderService.findAll();
    }

    @GET
    @Path("/page")
    // Returns a page of orders.
    public PageResult<OrderDto> getOrdersPage(@QueryParam("page") @DefaultValue("0") @Min(0) int page,
                                              @QueryParam("size") @DefaultValue("10") @Min(1) @Max(100) int size){
        return orderService.findAll(page, size);
    }

    @GET
    @Path("/customer/{id}")
    // Returns orders belonging to the specified customer.
    public List<OrderDto> getOrdersByCustomerId(@PathParam("id") Long id){
        return orderService.findByCustomer(id);
    }

    @GET
    @Path("/{id}")
    // Returns the order with the specified identifier.
    public OrderDto getOrder(@PathParam("id") Long id){
        return orderService.findById(id).orElseThrow(() -> notFound(id));
    }

    @POST
    // Creates an order from the validated request.
    public Response createOrder(@NotNull @Valid OrderRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(orderService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates an editable order.
    public Response updateOrder(@PathParam("id") Long id, @NotNull @Valid OrderRequest request) {
        return Response
                .status(Response.Status.OK)
                .entity(orderService.update(id, request).orElseThrow(() -> notFound(id)))
                .build();
    }

    @DELETE
    @Path("/{id}")
    // Deletes an editable order.
    public Response deleteOrder(@PathParam("id") Long id) {
        orderService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }

    @PUT
    @Path("/{id}/confirm")
    // Confirms a new order.
    public Response confirmOrder(@PathParam("id") Long id) {
        return Response
                .status(Response.Status.OK)
                .entity(orderService.confirm(id).orElseThrow(() -> notFound(id)))
                .build();
    }

    @PUT
    @Path("/{id}/cancel")
    // Cancels the order and marks any associated delivery cancelled.
    public Response cancelOrder(@PathParam("id") Long id) {
        return Response
                .status(Response.Status.OK)
                .entity(orderService.cancel(id).orElseThrow(() -> notFound(id)))
                .build();
    }

    @PUT
    @Path("/{id}/ship")
    // Ships a confirmed order with pending shipping.
    public Response shipOrder(@PathParam("id") Long id) {
        return Response
                .status(Response.Status.OK)
                .entity(orderService.ship(id).orElseThrow(() -> notFound(id)))
                .build();
    }

    @PUT
    @Path("/{id}/deliver")
    // Marks a shipped order as delivered.
    public Response deliverOrder(@PathParam("id") Long id) {
        return Response
                .status(Response.Status.OK)
                .entity(orderService.deliver(id).orElseThrow(() -> notFound(id)))
                .build();
    }



    // Creates a not-found exception for the specified order identifier.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Order " + id + " not found");
    }
}
