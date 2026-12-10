package com.black.blackincmegastore.financials.service;

import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;

/**
 * Defines the adapter used to register a payment from an invoice request.
 */

public interface InvoicePaymentHandler {
    void register(Long orderId, InvoicePaymentRequest request);
}
