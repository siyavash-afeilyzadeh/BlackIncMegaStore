package com.black.blackincmegastore.financials.service;

import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;

/**
 * Defines the adapter used to register a payment from an invoice request.
 */

public interface InvoicePaymentHandler {
    /**
     * Registers a payment against an order and returns its persistent identifier.
     *
     * @param orderId order receiving the payment
     * @param request validated payment details
     * @return identifier of the created payment
     */
    Long register(Long orderId, InvoicePaymentRequest request);
}
