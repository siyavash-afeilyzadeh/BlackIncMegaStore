package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.financials.qualifier.PaymentMethod;
import com.black.blackincmegastore.financials.service.InvoicePaymentHandler;
import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;

import static com.black.blackincmegastore.financials.entity.enums.PaymentType.*;

@ApplicationScoped
public class InvoicePaymentService {
    @Inject @PaymentMethod(CASH) InvoicePaymentHandler cash;
    @Inject @PaymentMethod(CARD) InvoicePaymentHandler card;
    @Inject @PaymentMethod(CHEQUE) InvoicePaymentHandler cheque;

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
