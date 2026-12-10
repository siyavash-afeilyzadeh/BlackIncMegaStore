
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

/**
 * Implements balance-aware deposits and withdrawals for bank accounts and cashboxes.
 */

@ApplicationScoped
@Loggable
@Transactional
public class TransactionServiceImpl implements TransactionService {
    @Inject
    TransactionRepository repository;
    @Inject
    BankAccountRepository bankAccountRepository;
    @Inject
    CashierRepository cashierRepository;
    @Inject
    TransactionMapper mapper;

    @Override
    // Performs the create operation.
    public TransactionDto create(TransactionRequest request) {
        validate(request);

        if (request.bankAccountId() != null && request.cashierId() != null)
            throw new BadRequestException("Select only one account or cashbox");

        if (request.bankAccountId() != null)
            return register(request.bankAccountId(), request)
                    .orElseThrow(() -> new NotFoundException("Bank account not found"));

        if (request.cashierId() != null)
            return registerCashbox(request.cashierId(), request)
                    .orElseThrow(() -> new NotFoundException("Cashbox not found"));

        throw new BadRequestException("Select a bank account or cashbox");
    }

    @Override
    // Registers a payment using this payment method.
    public Optional<TransactionDto> register(Long id, TransactionRequest request) {
        validate(request);

        if (request.cashierId() != null)
            throw new BadRequestException("A bank transaction cannot reference a cashbox");

        if (request.bankAccountId() != null && !request.bankAccountId().equals(id))
            throw new BadRequestException("Transaction account does not match the requested account");

        return bankAccountRepository.findByIdForUpdate(id).map(account -> {
            Transaction entry = mapper.toEntity(request);
            entry.setBankAccount(account);
            entry.setCashier(null);
            move(entry, signed(request.type(), request.amount()));
            return mapper.toDto(repository.save(entry));
        });
    }

    @Override
    // Registers a balance transaction for the specified cashbox.
    public Optional<TransactionDto> registerCashbox(Long id, TransactionRequest request) {
        validate(request);

        if (request.bankAccountId() != null)
            throw new BadRequestException("A cashbox transaction cannot reference a bank account");

        if (request.cashierId() != null && !request.cashierId().equals(id))
            throw new BadRequestException("Transaction cashbox does not match the requested cashbox");

        return cashierRepository.findByIdForUpdate(id).map(cashbox -> {
            Transaction entry = mapper.toEntity(request);
            entry.setCashier(cashbox);
            entry.setBankAccount(null);
            move(entry, signed(request.type(), request.amount()));
            return mapper.toDto(repository.save(entry));
        });
    }

    @Override
    // Returns the find by id result.
    public Optional<TransactionDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    // Returns the find all result.
    public List<TransactionDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    // Returns the find all result.
    public PageResult<TransactionDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Override
    // Returns transactions recorded for the specified bank account.
    public List<TransactionDto> findByBankAccount(Long id) {
        return mapper.toDtoList(repository.findByBankAccount(id));
    }

    @Override
    // Returns transactions recorded for the specified cashbox.
    public List<TransactionDto> findByCashbox(Long id) {
        return mapper.toDtoList(repository.findByCashbox(id));
    }

    @Override
    // Performs the update operation.
    public Optional<TransactionDto> update(Long id, TransactionRequest request) {
        validate(request);

        return repository.findByIdForUpdate(id).map(entry -> {
            checkManual(entry);
            checkSameDestination(entry, request);

            BigDecimal delta = signed(request.type(), request.amount())
                    .subtract(signed(entry.getTransactionType(), entry.getAmount()));

            move(entry, delta);
            mapper.updateEntity(request, entry);

            return mapper.toDto(entry);
        });
    }

    @Override
    // Performs the delete by id operation.
    public Optional<TransactionDto> deleteById(Long id) {
        return repository.findByIdForUpdate(id).map(entry -> {
            checkManual(entry);

            move(entry, signed(entry.getTransactionType(), entry.getAmount()).negate());
            repository.delete(entry);

            return mapper.toDto(entry);
        });
    }

    // Applies the signed balance change and rejects a negative resulting balance.
    private void move(Transaction entry, BigDecimal delta) {
        if (entry.getBankAccount() != null) {
            BankAccount account = bankAccountRepository
                    .findByIdForUpdate(entry.getBankAccount().getId())
                    .orElseThrow();

            BigDecimal balance = account.getBalance().add(delta);

            if (balance.signum() < 0)
                throw new BadRequestException("Insufficient bank account balance");

            account.setBalance(balance);
        } else {
            Cashier cashbox = cashierRepository
                    .findByIdForUpdate(entry.getCashier().getId())
                    .orElseThrow();

            BigDecimal balance = cashbox.getBalance().add(delta);

            if (balance.signum() < 0)
                throw new BadRequestException("Insufficient cashbox balance");

            cashbox.setBalance(balance);
        }
    }

    // Returns the balance effect for the transaction direction and amount.
    private BigDecimal signed(TransactionType type, BigDecimal amount) {
        return type == TransactionType.DEPOSIT ? amount : amount.negate();
    }

    // Validates required transaction values and supported monetary precision.
    private void validate(TransactionRequest request) {
        if (request.type() == null || request.amount() == null
                || request.amount().signum() <= 0
                || request.amount().scale() > 2
                || request.amount().precision() - request.amount().scale() > 17
                || request.description() == null
                || request.description().isBlank()) {
            throw new BadRequestException(
                    "A positive amount, transaction type and description are required"
            );
        }
    }

    // Prevents changing the account or cashbox assigned to a ledger entry.
    private void checkSameDestination(Transaction entry, TransactionRequest request) {
        boolean sameBankAccount = entry.getBankAccount() != null
                && request.bankAccountId() != null
                && entry.getBankAccount().getId().equals(request.bankAccountId())
                && request.cashierId() == null;

        boolean sameCashbox = entry.getCashier() != null
                && request.cashierId() != null
                && entry.getCashier().getId().equals(request.cashierId())
                && request.bankAccountId() == null;

        if (!sameBankAccount && !sameCashbox)
            throw new BadRequestException("The transaction account cannot be changed");
    }

    // Prevents direct edits to ledger entries generated by payments.
    private void checkManual(Transaction entry) {
        if (entry.getPaymentId() != null)
            throw new BadRequestException(
                    "Cancel the payment instead of changing its ledger entry"
            );
    }
}
