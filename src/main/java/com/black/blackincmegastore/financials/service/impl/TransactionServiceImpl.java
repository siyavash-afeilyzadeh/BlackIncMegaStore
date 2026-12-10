package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.financials.dto.transaction.*;
import com.black.blackincmegastore.financials.entity.*;
import com.black.blackincmegastore.financials.entity.enums.TransactionType;
import com.black.blackincmegastore.financials.mapper.TransactionMapper;
import com.black.blackincmegastore.financials.repository.*;
import com.black.blackincmegastore.financials.service.TransactionService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Loggable
@Transactional
public class TransactionServiceImpl implements TransactionService {
    @Inject TransactionRepository repository;
    @Inject BankAccountRepository bankAccountRepository;
    @Inject CashierRepository cashierRepository;
    @Inject TransactionMapper mapper;

    @Override
    public TransactionDto create(TransactionRequest request) {
        if (request.bankAccountId() != null)
            return register(request.bankAccountId(), request).orElseThrow(() -> new NotFoundException("Bank account not found"));
        if (request.cashierId() != null)
            return registerCashbox(request.cashierId(), request).orElseThrow(() -> new NotFoundException("Cashbox not found"));
        throw new BadRequestException("Select a bank account or cashbox");
    }

    @Override
    public Optional<TransactionDto> register(Long id, TransactionRequest request) {
        validate(request);
        return bankAccountRepository.findByIdForUpdate(id).map(account -> {
            Transaction entry = mapper.toEntity(request);
            entry.setBankAccount(account);
            move(entry, signed(request.type(), request.amount()));
            return mapper.toDto(repository.save(entry));
        });
    }

    @Override
    public Optional<TransactionDto> registerCashbox(Long id, TransactionRequest request) {
        validate(request);
        return cashierRepository.findByIdForUpdate(id).map(cashbox -> {
            Transaction entry = mapper.toEntity(request);
            entry.setCashier(cashbox);
            move(entry, signed(request.type(), request.amount()));
            return mapper.toDto(repository.save(entry));
        });
    }

    @Override
    public Optional<TransactionDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public List<TransactionDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    public PageResult<TransactionDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Override
    public List<TransactionDto> findByBankAccount(Long id) {
        return mapper.toDtoList(repository.findByBankAccount(id));
    }

    @Override
    public List<TransactionDto> findByCashbox(Long id) {
        return mapper.toDtoList(repository.findByCashbox(id));
    }

    @Override
    public Optional<TransactionDto> update(Long id, TransactionRequest request) {
        validate(request);
        return repository.findByIdForUpdate(id).map(entry -> {
            checkManual(entry);
            BigDecimal delta = signed(request.type(), request.amount())
                    .subtract(signed(entry.getTransactionType(), entry.getAmount()));
            move(entry, delta);
            mapper.updateEntity(request, entry);
            return mapper.toDto(entry);
        });
    }

    @Override
    public Optional<TransactionDto> deleteById(Long id) {
        return repository.findByIdForUpdate(id).map(entry -> {
            checkManual(entry);
            move(entry, signed(entry.getTransactionType(), entry.getAmount()).negate());
            repository.delete(entry);
            return mapper.toDto(entry);
        });
    }

    private void move(Transaction entry, BigDecimal delta) {
        if (entry.getBankAccount() != null) {
            BankAccount account = bankAccountRepository.findByIdForUpdate(entry.getBankAccount().getId()).orElseThrow();
            BigDecimal balance = account.getBalance().add(delta);
            if (balance.signum() < 0) throw new BadRequestException("Insufficient bank account balance");
            account.setBalance(balance);
        } else {
            Cashier cashbox = cashierRepository.findByIdForUpdate(entry.getCashier().getId()).orElseThrow();
            BigDecimal balance = cashbox.getBalance().add(delta);
            if (balance.signum() < 0) throw new BadRequestException("Insufficient cashbox balance");
            cashbox.setBalance(balance);
        }
    }

    private BigDecimal signed(TransactionType type, BigDecimal amount) {
        return type == TransactionType.DEPOSIT ? amount : amount.negate();
    }

    private void validate(TransactionRequest request) {
        if (request.type() == null || request.amount() == null || request.amount().signum() <= 0
                || request.amount().scale() > 2 || request.amount().precision() - request.amount().scale() > 17
                || request.description() == null || request.description().isBlank())
            throw new BadRequestException("A positive amount, transaction type and description are required");
    }

    private void checkManual(Transaction entry) {
        if (entry.getPaymentId() != null) throw new BadRequestException("Cancel the payment instead of changing its ledger entry");
    }
}
