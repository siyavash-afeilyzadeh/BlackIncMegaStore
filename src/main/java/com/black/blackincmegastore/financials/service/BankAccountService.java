package com.black.blackincmegastore.financials.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountDto;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountRequest;

import java.util.List;

public interface BankAccountService extends BaseService<BankAccountRequest, BankAccountDto> {

    List<BankAccountDto> findByBank(Long bankId);
}
