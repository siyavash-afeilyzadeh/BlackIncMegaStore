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

/**
 * Implements cash payment creation and management.
 */

@ApplicationScoped
@PaymentMethod(PaymentType.CASH)
@Loggable
public class CashPaymentServiceImpl implements CashPaymentService, InvoicePaymentHandler {
    @Inject
    // The posting dependency used by this component.
    private PaymentPostingService posting;

    @Override
    // Registers a payment using this payment method.
    public void register(Long orderId, InvoicePaymentRequest request) {
        create(new CashPaymentRequest(orderId, request.amount(), request.cashierId()));
    }

    @Inject
    // The repository dependency used by this component.
    private CashPaymentRepository repository;
    @Inject
    // The cashier repository dependency used by this component.
    private CashierRepository cashierRepository;
    @Inject
    // The mapper dependency used by this component.
    private CashPaymentMapper mapper;


    @Transactional
    @Override
    // Performs the create operation.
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
    // Returns the find by id result.
    public Optional<CashPaymentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Returns the find all result.
    public List<CashPaymentDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    // Returns the find all result.
    public PageResult<CashPaymentDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Performs the update operation.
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
    // Performs the delete by id operation.
    public Optional<CashPaymentDto> deleteById(Long id) {
        return repository.findById(id)
                .map(payment -> {
                    checkEditable(payment);
                    repository.delete(payment);
                    return mapper.toDto(payment);
                });
    }


    // Requires the payment to remain pending before allowing changes.
    private void checkEditable(CashPayment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentNotEditableException(payment.getId(), payment.getStatus());
        }
    }

    // Loads the referenced cashier or raises a cashier-not-found exception.
    private Cashier loadCashier(Long cashierId) {
        return cashierRepository.findById(cashierId)
                .orElseThrow(() -> new CashierNotFoundException(cashierId));
    }
}
