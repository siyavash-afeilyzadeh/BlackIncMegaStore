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

@ApplicationScoped
@Loggable
public class PaymentServiceImpl implements PaymentService {
    @Inject
    private PaymentRepository repository;
    @Inject
    private PaymentMapper mapper;
    @Inject
    private PaymentPostingService posting;

    @Transactional
    @Override
    public Optional<PaymentDto> cancel(Long id) {
        return posting.lockPayment(id, repository).map(payment -> {
            posting.release(payment, PaymentStatus.CANCELLED);
            return mapper.toDto(payment);
        });
    }


    @Transactional
    @Override
    public PaymentDto create(PaymentRequest request) {
        throw new jakarta.ws.rs.BadRequestException("Use cash, card or cheque payment service");
    }

    @Override
    public Optional<PaymentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public List<PaymentDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    public PageResult<PaymentDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Override
    public List<PaymentDto> findByOrder(Long orderId) {
        return mapper.toDtoList(repository.findByOrder(orderId));
    }

    @Transactional
    @Override
    public Optional<PaymentDto> update(Long id, PaymentRequest request) {
        return repository.findById(id)
                .map(payment -> {
                    checkEditable(payment);
                    throw new jakarta.ws.rs.BadRequestException("Use the specific payment service");
                });
    }

    @Transactional
    @Override
    public Optional<PaymentDto> deleteById(Long id) {
        return cancel(id);
    }


    private void checkEditable(Payment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentNotEditableException(payment.getId(), payment.getStatus());
        }
    }
}
