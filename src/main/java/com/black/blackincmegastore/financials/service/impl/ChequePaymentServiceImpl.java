package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.financials.dto.chequepayment.ChequePaymentDto;
import com.black.blackincmegastore.financials.dto.chequepayment.ChequePaymentRequest;
import com.black.blackincmegastore.financials.entity.Bank;
import com.black.blackincmegastore.financials.entity.ChequePayment;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import com.black.blackincmegastore.financials.exception.BankNotFoundException;
import com.black.blackincmegastore.financials.exception.InvalidPaymentStatusException;
import com.black.blackincmegastore.financials.exception.PaymentNotEditableException;
import com.black.blackincmegastore.financials.mapper.ChequePaymentMapper;
import com.black.blackincmegastore.financials.qualifier.PaymentMethod;
import com.black.blackincmegastore.financials.repository.BankRepository;
import com.black.blackincmegastore.financials.repository.ChequePaymentRepository;
import com.black.blackincmegastore.financials.service.ChequePaymentService;
import com.black.blackincmegastore.financials.service.InvoicePaymentHandler;
import com.black.blackincmegastore.financials.service.impl.PaymentPostingService;
import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implements cheque registration, clearing, bouncing, and pending payment management.
 */

@ApplicationScoped
@PaymentMethod(PaymentType.CHEQUE)
@Loggable
public class ChequePaymentServiceImpl implements ChequePaymentService, InvoicePaymentHandler {
    @Inject
    // The posting dependency used by this component.
    private PaymentPostingService posting;

    @Override
    // Registers a payment using this payment method.
    public void register(Long orderId, InvoicePaymentRequest request) {
        create(new ChequePaymentRequest(orderId, request.amount(), request.bankId(), request.chequeNumber(), request.dueDate(), request.bankAccountId()));
    }

    @Inject
    // The repository dependency used by this component.
    private ChequePaymentRepository repository;
    @Inject
    // The bank repository dependency used by this component.
    private BankRepository bankRepository;
    @Inject
    // The mapper dependency used by this component.
    private ChequePaymentMapper mapper;


    @Transactional
    @Override
    // Performs the create operation.
    public ChequePaymentDto create(ChequePaymentRequest request) {
        Bank bank = loadBank(request.bankId());

        ChequePayment payment = mapper.toEntity(request);
        if (request.chequeNumber() == null || request.chequeNumber().isBlank() || request.chequeNumber().length() > 20 || request.dueDate() == null)
            throw new jakarta.ws.rs.BadRequestException("Cheque number and due date are required");
        payment.setType(PaymentType.CHEQUE);
        payment.setBank(bank);
        posting.register(payment, request.bankAccountId());
        return mapper.toDto(repository.save(payment));
    }

    @Transactional
    @Override
    // Returns the find by id result.
    public Optional<ChequePaymentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Returns the find all result.
    public List<ChequePaymentDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    // Returns the find all result.
    public PageResult<ChequePaymentDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Performs the update operation.
    public Optional<ChequePaymentDto> update(Long id, ChequePaymentRequest request) {
        return posting.lockPayment(id, repository)
                .map(payment -> {
                    checkEditable(payment);
                    if (!payment.getOrderId().equals(request.orderId())) throw new jakarta.ws.rs.BadRequestException("Cannot move a cheque to another invoice");
                    posting.release(payment, PaymentStatus.CANCELLED);
                    Bank bank = loadBank(request.bankId());

                    mapper.updateEntity(request, payment);
                    payment.setBank(bank);
                    posting.register(payment, request.bankAccountId());
                    return mapper.toDto(payment);
                });
    }

    @Transactional
    @Override
    // Performs the delete by id operation.
    public Optional<ChequePaymentDto> deleteById(Long id) {
        return posting.lockPayment(id, repository)
                .map(payment -> {
                    checkEditable(payment);
                    posting.release(payment, PaymentStatus.CANCELLED);
                    return mapper.toDto(payment);
                });
    }

    @Transactional
    @Override
    // Performs the clear operation.
    public Optional<ChequePaymentDto> clear(Long id) {
        return posting.lockPayment(id, repository)
                .map(payment -> {
                    checkPending(payment);
                    posting.complete(payment);
                    return mapper.toDto(payment);
                });
    }

    @Transactional
    @Override
    // Performs the bounce operation.
    public Optional<ChequePaymentDto> bounce(Long id) {
        return posting.lockPayment(id, repository)
                .map(payment -> {
                    checkPending(payment);
                    posting.release(payment, PaymentStatus.FAILED);
                    return mapper.toDto(payment);
                });
    }


    // Requires the payment to remain pending before allowing changes.
    private void checkEditable(ChequePayment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentNotEditableException(payment.getId(), payment.getStatus());
        }
    }


    // Requires the cheque to remain pending before clearing or bouncing it.
    private void checkPending(ChequePayment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new InvalidPaymentStatusException(payment.getId(), payment.getStatus());
        }
    }

    // Loads the referenced bank or raises a bank-not-found exception.
    private Bank loadBank(Long bankId) {
        return bankRepository.findById(bankId)
                .orElseThrow(() -> new BankNotFoundException(bankId));
    }
}
