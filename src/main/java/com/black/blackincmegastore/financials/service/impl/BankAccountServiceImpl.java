package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountDto;
import com.black.blackincmegastore.financials.dto.bankaccount.BankAccountRequest;
import com.black.blackincmegastore.financials.entity.Bank;
import com.black.blackincmegastore.financials.entity.BankAccount;
import com.black.blackincmegastore.financials.exception.BankNotFoundException;
import com.black.blackincmegastore.financials.exception.DuplicateAccountNumberException;
import com.black.blackincmegastore.financials.mapper.BankAccountMapper;
import com.black.blackincmegastore.financials.repository.BankAccountRepository;
import com.black.blackincmegastore.financials.repository.BankRepository;
import com.black.blackincmegastore.financials.repository.PaymentRepository;
import com.black.blackincmegastore.financials.service.BankAccountService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Implements bank account management and account deletion safeguards.
 */


@ApplicationScoped
@Loggable
public class BankAccountServiceImpl implements BankAccountService {
    @Inject
    // The bank account repository dependency used by this component.
    private BankAccountRepository bankAccountRepository;

    @Inject
    // The bank repository dependency used by this component.
    private BankRepository bankRepository;

    @Inject
    // The bank account mapper dependency used by this component.
    private BankAccountMapper bankAccountMapper;
    @Inject
    // The payments dependency used by this component.
    private PaymentRepository payments;

    @Transactional
    @Override
    // Performs the create operation.
    public BankAccountDto create(BankAccountRequest request) {
        checkAccountNumberIsFree(request, null);
        Bank bank = loadBank(request.bankId());
        BankAccount account = bankAccountMapper.toEntity(request);
        account.setBank(bank);
        account.setBalance(BigDecimal.ZERO);
        return bankAccountMapper.toDto(bankAccountRepository.save(account));
    }

    @Transactional
    @Override
    // Returns the find by id result.
    public Optional<BankAccountDto> findById(Long id) {
        return bankAccountRepository.findById(id).map(bankAccountMapper::toDto);
    }

    @Transactional
    @Override
    // Returns the find all result.
    public List<BankAccountDto> findAll() {
        return bankAccountMapper.toDtoList(bankAccountRepository.findAll());
    }

    @Transactional
    @Override
    // Returns the find all result.
    public PageResult<BankAccountDto> findAll(int page, int size) {
        return bankAccountRepository.findPage(page, size).map(bankAccountMapper::toDto);
    }

    @Transactional
    @Override
    // Returns accounts associated with the specified bank.
    public List<BankAccountDto> findByBank(Long bankId) {
        return bankAccountMapper.toDtoList(bankAccountRepository.findByBank(bankId));
    }

    @Transactional
    @Override
    // Performs the update operation.
    public Optional<BankAccountDto> update(Long id, BankAccountRequest request) {
        return bankAccountRepository.findById(id)
                .map(account -> {
                    checkAccountNumberIsFree(request, id);
                    Bank bank = loadBank(request.bankId());
                    bankAccountMapper.updateEntity(request, account);
                    account.setBank(bank);
                    return bankAccountMapper.toDto(account);
                });
    }

    @Transactional
    @Override
    // Performs the delete by id operation.
    public Optional<BankAccountDto> deleteById(Long id) {
        return bankAccountRepository.findByIdForUpdate(id)
                .map(account -> {
                    if (account.getBalance().signum() != 0 || payments.hasAccountPayments(id))
                        throw new BadRequestException("Account has a balance or active payments");
                    bankAccountRepository.delete(account);
                    return bankAccountMapper.toDto(account);
                });
    }


    // Rejects an account number already used by another account.
    private void checkAccountNumberIsFree(BankAccountRequest request, Long currentId) {
        bankAccountRepository.findByAccountNumber(request.accountNumber())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateAccountNumberException(request.accountNumber());
                });
    }

    // Loads the referenced bank or raises a bank-not-found exception.
    private Bank loadBank(Long bankId) {
        return bankRepository.findById(bankId)
                .orElseThrow(() -> new BankNotFoundException(bankId));
    }
}
