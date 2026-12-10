package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.financials.qualifier.PaymentMethod;
import com.black.blackincmegastore.financials.service.InvoicePaymentHandler;
import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;

import static com.black.blackincmegastore.financials.entity.enums.PaymentType.*;

/**
 * Dispatches invoice payment requests to the handler for the selected payment method.
 */

@ApplicationScoped
public class InvoicePaymentService {
    // The cash dependency used by this component.
    @Inject @PaymentMethod(CASH) InvoicePaymentHandler cash;
    // The card dependency used by this component.
    @Inject @PaymentMethod(CARD) InvoicePaymentHandler card;
    // The cheque dependency used by this component.
    @Inject @PaymentMethod(CHEQUE) InvoicePaymentHandler cheque;

    /**
     * Routes an order payment to the handler selected by its payment type.
     *
     * @param orderId order receiving the payment
     * @param request payment method and method-specific details
     * @return identifier of the created payment
     * @throws jakarta.ws.rs.BadRequestException if the request or payment type is missing
     */
    public Long register(Long orderId, InvoicePaymentRequest request) {
        if (request == null) throw new BadRequestException("Payment details are required");
        if (request.type() == null) throw new BadRequestException("Payment type is required");
        switch (request.type()) {
            case CASH -> { return cash.register(orderId, request); }
            case CARD -> { return card.register(orderId, request); }
            case CHEQUE -> { return cheque.register(orderId, request); }
        }
        throw new BadRequestException("Unsupported payment type");
    }
}
