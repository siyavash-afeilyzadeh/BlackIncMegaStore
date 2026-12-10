package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.financials.dto.bank.BankDto;
import com.black.blackincmegastore.financials.dto.bank.BankRequest;
import com.black.blackincmegastore.financials.entity.Bank;
import com.black.blackincmegastore.financials.exception.BankInUseException;
import com.black.blackincmegastore.financials.exception.DuplicateBankCodeException;
import com.black.blackincmegastore.financials.mapper.BankMapper;
import com.black.blackincmegastore.financials.repository.BankAccountRepository;
import com.black.blackincmegastore.financials.repository.BankRepository;
import com.black.blackincmegastore.financials.service.BankService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implements bank management and bank usage checks.
 */

@ApplicationScoped
@Loggable
public class BankServiceImpl implements BankService {
    @Inject
    // The repository dependency used by this component.
    private BankRepository repository;
    @Inject
    // The bank account repository dependency used by this component.
    private BankAccountRepository bankAccountRepository;
    @Inject
    // The bank mapper dependency used by this component.
    private BankMapper bankMapper;

    @Transactional
    @Override
    // Performs the create operation.
    public BankDto create(BankRequest request) {
        checkCodeIsFree(request, null);
        Bank bank = bankMapper.toEntity(request);
        return bankMapper.toDto(repository.save(bank));
    }

    @Override
    // Returns the find by id result.
    public Optional<BankDto> findById(Long id) {
        return repository.findById(id).map(bankMapper::toDto);
    }

    @Override
    // Returns the find all result.
    public List<BankDto> findAll() {
        return bankMapper.toDtoList(repository.findAll());
    }

    @Override
    // Returns the find all result.
    public PageResult<BankDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(bankMapper::toDto);
    }

    @Transactional
    @Override
    // Performs the update operation.
    public Optional<BankDto> update(Long id, BankRequest request) {
        return repository.findById(id)
                .map(bank -> {
                    checkCodeIsFree(request, id);
                    bankMapper.updateEntity(request, bank);
                    return bankMapper.toDto(bank);
                });
    }

    @Transactional
    @Override
    // Performs the delete by id operation.
    public Optional<BankDto> deleteById(Long id) {
        return repository.findById(id)
                .map(bank -> {
                    checkNotInUse(id);
                    repository.delete(bank);
                    return bankMapper.toDto(bank);
                });
    }


    // Rejects a bank code already used by another bank.
    private void checkCodeIsFree(BankRequest request, Long currentId) {
        repository.findByCode(request.bankCode())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateBankCodeException(request.bankCode());
                });
    }


    // Rejects bank deletion while bank accounts still reference it.
    private void checkNotInUse(Long bankId) {
        if (bankAccountRepository.countByBank(bankId) > 0) {
            throw new BankInUseException(bankId);
        }
    }
}
