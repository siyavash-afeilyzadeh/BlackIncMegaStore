package com.black.blackincmegastore.financials.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.financials.dto.transaction.TransactionDto;
import com.black.blackincmegastore.financials.dto.transaction.TransactionRequest;
import com.black.blackincmegastore.financials.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Maps financial transaction entities and requests to API DTOs.
 */


@Mapper(config = MapStructConfig.class)
public interface TransactionMapper extends BaseMapper<Transaction, TransactionDto, TransactionRequest> {
    @Override
    @Mapping(target = "bankAccountId", source = "bankAccount.id")
    @Mapping(target = "cashierId", source = "cashier.id")
    @Mapping(target = "type", source = "transactionType")
    TransactionDto toDto(Transaction entity);

    @Override
    @Mapping(target = "transactionType", source = "type")
    Transaction toEntity(TransactionRequest request);

    @Override
    @Mapping(target = "transactionType", source = "type")
    void updateEntity(TransactionRequest request, @MappingTarget Transaction entity);
}
