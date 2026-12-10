package com.black.blackincmegastore.financials.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.financials.dto.payment.PaymentDto;
import com.black.blackincmegastore.financials.dto.payment.PaymentRequest;

import java.util.List;
import java.util.Optional;

/**
 * Defines common payment queries and cancellation operations.
 */

public interface PaymentService extends BaseService<PaymentRequest, PaymentDto> {


    List<PaymentDto> findByOrder(Long orderId);
    Optional<PaymentDto> cancel(Long id);
}
