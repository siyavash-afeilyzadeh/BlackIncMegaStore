package com.black.blackincmegastore.financials.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.financials.dto.cashier.CashierDto;
import com.black.blackincmegastore.financials.dto.cashier.CashierRequest;
import com.black.blackincmegastore.financials.entity.Cashier;
import org.mapstruct.Mapper;

@Mapper(config = MapStructConfig.class)
public interface CashierMapper extends BaseMapper<Cashier, CashierDto, CashierRequest> {
}
