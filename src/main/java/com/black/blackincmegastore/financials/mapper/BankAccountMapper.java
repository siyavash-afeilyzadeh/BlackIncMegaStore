package com.black.blackincmegastore.financials.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountDto;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountRequest;
import com.black.blackincmegastore.financials.entity.BankAccount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Maps bank account entities and requests to API DTOs.
 */

@Mapper(config = MapStructConfig.class)
public interface BankAccountMapper extends BaseMapper<BankAccount, BankAccountDto, BankAccountRequest> {
    @Override
    @Mapping(target = "bankId", source = "bank.id")
    @Mapping(target = "bankName", source = "bank.bankName")
    BankAccountDto toDto(BankAccount entity);
}
