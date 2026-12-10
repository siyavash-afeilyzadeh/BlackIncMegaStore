package com.black.blackincmegastore.financials.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.financials.dto.cardpayment.CardPaymentDto;
import com.black.blackincmegastore.financials.dto.cardpayment.CardPaymentRequest;
import com.black.blackincmegastore.financials.entity.CardPayment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Maps card payment entities and requests to API DTOs.
 */


@Mapper(config = MapStructConfig.class)
public interface CardPaymentMapper extends BaseMapper<CardPayment, CardPaymentDto, CardPaymentRequest> {
    @Override
    @Mapping(target = "bankAccountId", source = "bankAccount.id")
    CardPaymentDto toDto(CardPayment entity);
}
