package com.black.blackincmegastore.financials.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.financials.dto.chequepayment.ChequePaymentDto;
import com.black.blackincmegastore.financials.dto.chequepayment.ChequePaymentRequest;

import java.util.Optional;

public interface ChequePaymentService extends BaseService<ChequePaymentRequest, ChequePaymentDto> {


    Optional<ChequePaymentDto> clear(Long id);


    Optional<ChequePaymentDto> bounce(Long id);
}
