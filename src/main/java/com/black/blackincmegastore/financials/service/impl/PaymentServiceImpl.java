package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.financials.dto.payment.PaymentDto;
import com.black.blackincmegastore.financials.dto.payment.PaymentRequest;
import com.black.blackincmegastore.financials.entity.Payment;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.exception.PaymentNotEditableException;
import com.black.blackincmegastore.financials.mapper.PaymentMapper;
import com.black.blackincmegastore.financials.repository.PaymentRepository;
import com.black.blackincmegastore.financials.service.PaymentService;
import com.black.blackincmegastore.financials.service.impl.PaymentPostingService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implements common payment queries and cancellation while directing creation to typed services.
 */

@ApplicationScoped
@Loggable
public class PaymentServiceImpl implements PaymentService {
    @Inject
    // The repository dependency used by this component.
    private PaymentRepository repository;
    @Inject
    // The mapper dependency used by this component.
    private PaymentMapper mapper;
    @Inject
    // The posting dependency used by this component.
    private PaymentPostingService posting;

    @Transactional
    @Override
    // Cancels a payment and releases or reverses its financial posting.
    public Optional<PaymentDto> cancel(Long id) {
        return posting.lockPayment(id, repository).map(payment -> {
            posting.release(payment, PaymentStatus.CANCELLED);
            return mapper.toDto(payment);
        });
    }


    @Transactional
    @Override
    // Performs the create operation.
    public PaymentDto create(PaymentRequest request) {
        throw new jakarta.ws.rs.BadRequestException("Use cash, card or cheque payment service");
    }

    @Override
    // Returns the find by id result.
    public Optional<PaymentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    // Returns the find all result.
    public List<PaymentDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    // Returns the find all result.
    public PageResult<PaymentDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Override
    // Returns payments associated with the specified invoice.
    public List<PaymentDto> findByOrder(Long orderId) {
        return mapper.toDtoList(repository.findByOrder(orderId));
    }

    @Transactional
    @Override
    // Performs the update operation.
    public Optional<PaymentDto> update(Long id, PaymentRequest request) {
        return repository.findById(id)
                .map(payment -> {
                    checkEditable(payment);
                    throw new jakarta.ws.rs.BadRequestException("Use the specific payment service");
                });
    }

    @Transactional
    @Override
    // Performs the delete by id operation.
    public Optional<PaymentDto> deleteById(Long id) {
        return cancel(id);
    }


    // Requires the payment to remain pending before allowing changes.
    private void checkEditable(Payment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentNotEditableException(payment.getId(), payment.getStatus());
        }
    }
}
