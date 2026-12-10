package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.financials.dto.cashier.CashierDto;
import com.black.blackincmegastore.financials.dto.cashier.CashierRequest;
import com.black.blackincmegastore.financials.entity.Cashier;
import com.black.blackincmegastore.financials.entity.Transaction;
import com.black.blackincmegastore.financials.entity.enums.TransactionType;
import com.black.blackincmegastore.financials.exception.DuplicateEmployeeCodeException;
import com.black.blackincmegastore.financials.mapper.CashierMapper;
import com.black.blackincmegastore.financials.repository.CashierRepository;
import com.black.blackincmegastore.financials.repository.PaymentRepository;
import com.black.blackincmegastore.financials.repository.TransactionRepository;
import com.black.blackincmegastore.financials.service.CashierService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
@Loggable
public class CashierServiceImpl implements CashierService {
    @Inject
    private CashierRepository repository;
    @Inject
    private CashierMapper mapper;
    @Inject
    private TransactionRepository transactions;
    @Inject
    private PaymentRepository payments;

    @Transactional
    @Override
    public CashierDto create(CashierRequest request) {
        checkEmployeeCodeIsFree(request, null);
        Cashier cashier = mapper.toEntity(request);
        BigDecimal opening = request.openingBalance() == null ? BigDecimal.ZERO : request.openingBalance();
        if (opening.signum() < 0 || opening.scale() > 2) throw new BadRequestException("Invalid opening balance");
        cashier.setBalance(opening);
        repository.save(cashier);
        if (opening.signum() > 0) transactions.save(Transaction.builder().cashier(cashier).amount(opening)
                .transactionType(TransactionType.DEPOSIT).description("Opening cashbox balance").build());
        return mapper.toDto(cashier);
    }

    @Override
    public Optional<CashierDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public List<CashierDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    public PageResult<CashierDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    public Optional<CashierDto> update(Long id, CashierRequest request) {
        return repository.findById(id)
                .map(cashier -> {
                    checkEmployeeCodeIsFree(request, id);
                    mapper.updateEntity(request, cashier);
                    return mapper.toDto(cashier);
                });
    }

    @Transactional
    @Override
    public Optional<CashierDto> deleteById(Long id) {
        return repository.findByIdForUpdate(id)
                .map(cashier -> {
                    if (cashier.getBalance().signum() != 0) throw new BadRequestException("An active cashbox balance cannot be deleted");
                    if (payments.hasCashboxPayments(id)) throw new BadRequestException("Cashbox is used by an active payment");
                    repository.delete(cashier);
                    return mapper.toDto(cashier);
                });
    }


    private void checkEmployeeCodeIsFree(CashierRequest request, Long currentId) {
        repository.findByEmployeeCode(request.employeeCode())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateEmployeeCodeException(request.employeeCode());
                });
    }
}
