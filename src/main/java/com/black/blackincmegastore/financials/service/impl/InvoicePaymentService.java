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

    // Registers a payment using this payment method.
    public void register(Long orderId, InvoicePaymentRequest request) {
        if (request == null) return;
        if (request.type() == null) throw new BadRequestException("Payment type is required");
        switch (request.type()) {
            case CASH -> cash.register(orderId, request);
            case CARD -> card.register(orderId, request);
            case CHEQUE -> cheque.register(orderId, request);
        }
    }
}
