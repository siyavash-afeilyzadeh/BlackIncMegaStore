package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.payment.PaymentDto;
import com.black.blackincmegastore.financials.service.PaymentService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/**
 * Exposes common payment queries and cancellation.
 */


@RequestScoped
@Path("/payments")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PaymentApi {
    @Inject
    // The payment service dependency used by this component.
    private PaymentService paymentService;


    @GET
    // Returns all payments or filters them by invoice identifier.
    public List<PaymentDto> getPayments(@QueryParam("orderId") Long orderId) {
        if (orderId == null) {
            return paymentService.findAll();
        }
        return paymentService.findByOrder(orderId);
    }

    @GET
    @Path("/{id}")
    // Returns the payment with the requested identifier or responds with HTTP 404.
    public PaymentDto getPayment(@PathParam("id") Long id) {
        return paymentService.findById(id)
                .orElseThrow(() -> new NotFoundException("Payment " + id + " not found"));
    }

    @POST
    @Path("/{id}/cancel")
    // Cancels a payment and releases or reverses its financial posting.
    public PaymentDto cancel(@PathParam("id") Long id) {
        return paymentService.cancel(id).orElseThrow(() -> new NotFoundException("Payment " + id + " not found"));
    }
}
