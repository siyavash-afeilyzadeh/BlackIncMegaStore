package com.black.blackincmegastore.financials.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.financials.dto.chequepayment.ChequePaymentDto;
import com.black.blackincmegastore.financials.dto.chequepayment.ChequePaymentRequest;
import com.black.blackincmegastore.financials.entity.ChequePayment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Maps cheque payment entities and requests to API DTOs.
 */


@Mapper(config = MapStructConfig.class)
public interface ChequePaymentMapper extends BaseMapper<ChequePayment, ChequePaymentDto, ChequePaymentRequest> {
    @Override
    @Mapping(target = "bankId", source = "bank.id")
    @Mapping(target = "bankAccountId", source = "bankAccount.id")
    ChequePaymentDto toDto(ChequePayment entity);
}
