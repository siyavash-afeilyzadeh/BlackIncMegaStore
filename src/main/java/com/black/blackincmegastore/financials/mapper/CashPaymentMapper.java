package com.black.blackincmegastore.financials.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.financials.dto.cashpayment.CashPaymentDto;
import com.black.blackincmegastore.financials.dto.cashpayment.CashPaymentRequest;
import com.black.blackincmegastore.financials.entity.CashPayment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Maps cash payment entities and requests to API DTOs.
 */


@Mapper(config = MapStructConfig.class)
public interface CashPaymentMapper extends BaseMapper<CashPayment, CashPaymentDto, CashPaymentRequest> {
    @Override
    @Mapping(target = "cashierId", source = "cashier.id")
    @Mapping(target = "bankAccountId", source = "bankAccount.id")
    CashPaymentDto toDto(CashPayment entity);
}
