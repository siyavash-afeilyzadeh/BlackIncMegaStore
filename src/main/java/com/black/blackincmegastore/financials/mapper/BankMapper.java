package com.black.blackincmegastore.financials.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.financials.dto.bank.BankDto;
import com.black.blackincmegastore.financials.dto.bank.BankRequest;
import com.black.blackincmegastore.financials.entity.Bank;
import org.mapstruct.Mapper;

/**
 * Maps bank entities and requests to API DTOs.
 */

@Mapper(config = MapStructConfig.class)
public interface BankMapper extends BaseMapper<Bank, BankDto, BankRequest> {
}
