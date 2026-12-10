package com.black.blackincmegastore.financials.rest;

import com.black.blackincmegastore.financials.dto.cashpayment.CashPaymentDto;
import com.black.blackincmegastore.financials.dto.cashpayment.CashPaymentRequest;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import com.black.blackincmegastore.financials.qualifier.PaymentMethod;
import com.black.blackincmegastore.financials.service.CashPaymentService;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@RequestScoped
@Path("/payments/cash")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CashPaymentApi {
    @Inject
    @PaymentMethod(PaymentType.CASH)
    private CashPaymentService cashPaymentService;

    @GET
    public List<CashPaymentDto> findAll() {
        return cashPaymentService.findAll();
    }

    @GET
    @Path("/{id}")
    public CashPaymentDto findById(@PathParam("id") Long id) {
        return cashPaymentService.findById(id).orElseThrow(() -> new NotFoundException("Payment " + id + " not found"));
    }

    @POST
    public Response createCashPayment(@NotNull @Valid CashPaymentRequest request) {
        return Response
                .status(Response.Status.CREATED)
                .entity(cashPaymentService.create(request))
                .build();
    }
}
