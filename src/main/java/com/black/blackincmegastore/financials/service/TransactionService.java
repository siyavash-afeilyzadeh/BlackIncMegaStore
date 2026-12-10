package com.black.blackincmegastore.financials.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.financials.dto.transaction.TransactionDto;
import com.black.blackincmegastore.financials.dto.transaction.TransactionRequest;

import java.util.List;
import java.util.Optional;

/**
 * Defines ledger operations for bank accounts and cashier cashboxes.
 */

public interface TransactionService extends BaseService<TransactionRequest, TransactionDto> {

    List<TransactionDto> findByBankAccount(Long bankAccountId);


    Optional<TransactionDto> register(Long bankAccountId, TransactionRequest request);
    List<TransactionDto> findByCashbox(Long id);
    Optional<TransactionDto> registerCashbox(Long id, TransactionRequest request);
}
