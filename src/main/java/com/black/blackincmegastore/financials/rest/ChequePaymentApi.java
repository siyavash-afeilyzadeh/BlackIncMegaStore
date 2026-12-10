package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.chequepayment.ChequePaymentDto;
import com.black.blackincmegastore.financials.dto.chequepayment.ChequePaymentRequest;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import com.black.blackincmegastore.financials.qualifier.PaymentMethod;
import com.black.blackincmegastore.financials.service.ChequePaymentService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Exposes cheque payment and lifecycle endpoints.
 */

@RequestScoped
@Path("/payments/cheque")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ChequePaymentApi {
    @Inject
    @PaymentMethod(PaymentType.CHEQUE)
    // The cheque payment service dependency used by this component.
    private ChequePaymentService chequePaymentService;

    @GET
    // Returns the find all result.
    public List<ChequePaymentDto> findAll() {
        return chequePaymentService.findAll();
    }

    @GET
    @Path("/{id}")
    // Returns the find by id result.
    public ChequePaymentDto findById(@PathParam("id") Long id) {
        return chequePaymentService.findById(id).orElseThrow(() -> new NotFoundException("Payment " + id + " not found"));
    }

    @POST
    // Registers a cheque payment in pending status.
    public Response createChequePayment(@NotNull @Valid ChequePaymentRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(chequePaymentService.create(request))
                .build();
    }

    @PUT
    @Path("/{id}")
    // Updates a pending cheque without moving it to another invoice.
    public ChequePaymentDto updateChequePayment(@PathParam("id") Long id, @NotNull @Valid ChequePaymentRequest request) {
        return chequePaymentService.update(id, request).orElseThrow(() -> notFound(id));
    }

    @DELETE
    @Path("/{id}")
    // Cancels a pending cheque payment.
    public Response deleteChequePayment(@PathParam("id") Long id) {
        chequePaymentService.deleteById(id).orElseThrow(() -> notFound(id));
        return Response.noContent().build();
    }


    @POST
    @Path("/{id}/clear")
    @Consumes(MediaType.WILDCARD)
    // Clears and posts a pending cheque.
    public ChequePaymentDto clearChequePayment(@PathParam("id") Long id) {
        return chequePaymentService.clear(id).orElseThrow(() -> notFound(id));
    }

    @POST
    @Path("/{id}/bounce")
    @Consumes(MediaType.WILDCARD)
    // Marks a pending cheque as failed and releases its reserved invoice amount.
    public ChequePaymentDto bounceChequePayment(@PathParam("id") Long id) {
        return chequePaymentService.bounce(id).orElseThrow(() -> notFound(id));
    }

    // Creates an HTTP 404 exception for the missing financial resource.
    private NotFoundException notFound(Long id) {
        return new NotFoundException("Cheque " + id + " not found");
    }
}
