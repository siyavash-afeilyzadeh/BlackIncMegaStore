package com.black.blackincmegastore.financials.service;

import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;

public interface InvoicePaymentHandler {
    void register(Long orderId, InvoicePaymentRequest request);
}
