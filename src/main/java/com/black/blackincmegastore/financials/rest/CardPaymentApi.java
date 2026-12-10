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

@RequestScoped
@Path("/payments/card")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CardPaymentApi {
    @Inject
    @PaymentMethod(PaymentType.CARD)
    private CardPaymentService cardPaymentService;

    @GET
    public List<CardPaymentDto> findAll() {
        return cardPaymentService.findAll();
    }

    @GET
    @Path("/{id}")
    public CardPaymentDto findById(@PathParam("id") Long id) {
        return cardPaymentService.findById(id).orElseThrow(() -> new NotFoundException("Payment " + id + " not found"));
    }

    @POST
    public Response createCardPayment(@NotNull @Valid CardPaymentRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(cardPaymentService.create(request))
                .build();
    }
}
