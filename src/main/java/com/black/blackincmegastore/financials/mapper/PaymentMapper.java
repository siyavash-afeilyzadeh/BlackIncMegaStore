package com.black.blackincmegastore.financials.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.financials.dto.payment.PaymentDto;
import com.black.blackincmegastore.financials.dto.payment.PaymentRequest;
import com.black.blackincmegastore.financials.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Maps common payment entities and requests to API DTOs.
 */


@Mapper(config = MapStructConfig.class)
public interface PaymentMapper extends BaseMapper<Payment, PaymentDto, PaymentRequest> {
    @Override
    @Mapping(target = "bankAccountId", source = "bankAccount.id")
    PaymentDto toDto(Payment entity);


}
