package com.black.blackincmegastore.financials.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountDto;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountRequest;

import java.util.List;

/**
 * Defines operations for managing bank accounts.
 */

public interface BankAccountService extends BaseService<BankAccountRequest, BankAccountDto> {

    List<BankAccountDto> findByBank(Long bankId);
}
