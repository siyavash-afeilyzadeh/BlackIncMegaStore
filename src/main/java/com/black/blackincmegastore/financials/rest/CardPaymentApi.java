package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.cardpayment.CardPaymentDto;
import com.black.blackincmegastore.financials.dto.cardpayment.CardPaymentRequest;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import com.black.blackincmegastore.financials.qualifier.PaymentMethod;
import com.black.blackincmegastore.financials.service.CardPaymentService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

/**
 * Exposes card payment endpoints.
 */

@RequestScoped
@Path("/payments/card")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CardPaymentApi {
    @Inject
    @PaymentMethod(PaymentType.CARD)
    // The card payment service dependency used by this component.
    private CardPaymentService cardPaymentService;

    @GET
    // Returns the find all result.
    public List<CardPaymentDto> findAll() {
        return cardPaymentService.findAll();
    }

    @GET
    @Path("/{id}")
    // Returns the find by id result.
    public CardPaymentDto findById(@PathParam("id") Long id) {
        return cardPaymentService.findById(id).orElseThrow(() -> new NotFoundException("Payment " + id + " not found"));
    }

    @POST
    // Creates and immediately posts a card payment.
    public Response createCardPayment(@NotNull @Valid CardPaymentRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(cardPaymentService.create(request))
                .build();
    }
}
