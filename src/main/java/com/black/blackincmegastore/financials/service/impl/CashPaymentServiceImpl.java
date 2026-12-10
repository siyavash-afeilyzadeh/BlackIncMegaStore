package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.financials.dto.cashpayment.CashPaymentDto;
import com.black.blackincmegastore.financials.dto.cashpayment.CashPaymentRequest;
import com.black.blackincmegastore.financials.entity.CashPayment;
import com.black.blackincmegastore.financials.entity.Cashier;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import com.black.blackincmegastore.financials.exception.CashierNotFoundException;
import com.black.blackincmegastore.financials.exception.PaymentNotEditableException;
import com.black.blackincmegastore.financials.mapper.CashPaymentMapper;
import com.black.blackincmegastore.financials.qualifier.PaymentMethod;
import com.black.blackincmegastore.financials.repository.CashPaymentRepository;
import com.black.blackincmegastore.financials.repository.CashierRepository;
import com.black.blackincmegastore.financials.service.CashPaymentService;
import com.black.blackincmegastore.financials.service.InvoicePaymentHandler;
import com.black.blackincmegastore.financials.service.impl.PaymentPostingService;
import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@PaymentMethod(PaymentType.CASH)
@Loggable
public class CashPaymentServiceImpl implements CashPaymentService, InvoicePaymentHandler {
    @Inject
    private PaymentPostingService posting;

    @Override
    public void register(Long orderId, InvoicePaymentRequest request) {
        create(new CashPaymentRequest(orderId, request.amount(), request.cashierId()));
    }

    @Inject
    private CashPaymentRepository repository;
    @Inject
    private CashierRepository cashierRepository;
    @Inject
    private CashPaymentMapper mapper;


    @Transactional
    @Override
    public CashPaymentDto create(CashPaymentRequest request) {
        Cashier cashier = loadCashier(request.cashierId());

        CashPayment payment = mapper.toEntity(request);
        payment.setType(PaymentType.CASH);
        payment.setCashier(cashier);
        posting.register(payment, null);
        repository.save(payment);
        posting.complete(payment);
        return mapper.toDto(payment);
    }

    @Transactional
    @Override
    public Optional<CashPaymentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Transactional
    @Override
    public List<CashPaymentDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    public PageResult<CashPaymentDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    public Optional<CashPaymentDto> update(Long id, CashPaymentRequest request) {
        return repository.findById(id)
                .map(payment -> {
                    checkEditable(payment);
                    Cashier cashier = loadCashier(request.cashierId());

                    mapper.updateEntity(request, payment);
                    payment.setCashier(cashier);
                    return mapper.toDto(payment);
                });
    }

    @Transactional
    @Override
    public Optional<CashPaymentDto> deleteById(Long id) {
        return repository.findById(id)
                .map(payment -> {
                    checkEditable(payment);
                    repository.delete(payment);
                    return mapper.toDto(payment);
                });
    }


    private void checkEditable(CashPayment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentNotEditableException(payment.getId(), payment.getStatus());
        }
    }

    private Cashier loadCashier(Long cashierId) {
        return cashierRepository.findById(cashierId)
                .orElseThrow(() -> new CashierNotFoundException(cashierId));
    }
}
