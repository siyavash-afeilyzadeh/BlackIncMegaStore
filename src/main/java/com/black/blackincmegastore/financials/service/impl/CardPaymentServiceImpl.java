package com.black.blackincmegastore.financials.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.logging.Loggable;
import com.black.blackincmegastore.financials.dto.cardpayment.CardPaymentDto;
import com.black.blackincmegastore.financials.dto.cardpayment.CardPaymentRequest;
import com.black.blackincmegastore.financials.entity.CardPayment;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import com.black.blackincmegastore.financials.exception.PaymentNotEditableException;
import com.black.blackincmegastore.financials.mapper.CardPaymentMapper;
import com.black.blackincmegastore.financials.qualifier.PaymentMethod;
import com.black.blackincmegastore.financials.repository.CardPaymentRepository;
import com.black.blackincmegastore.financials.service.CardPaymentService;
import com.black.blackincmegastore.financials.service.InvoicePaymentHandler;
import com.black.blackincmegastore.financials.service.impl.PaymentPostingService;
import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
@PaymentMethod(PaymentType.CARD)
@Loggable
public class CardPaymentServiceImpl implements CardPaymentService, InvoicePaymentHandler {
    @Inject
    private PaymentPostingService posting;

    @Override
    public void register(Long orderId, InvoicePaymentRequest request) {
        create(new CardPaymentRequest(orderId, request.amount(), request.cardLastDigits(), request.trackingCode(), request.bankAccountId()));
    }

    @Inject
    private CardPaymentRepository repository;
    @Inject
    private CardPaymentMapper mapper;


    @Transactional
    @Override
    public CardPaymentDto create(CardPaymentRequest request) {
        CardPayment payment = mapper.toEntity(request);
        if (request.cardLastDigits() == null || !request.cardLastDigits().matches("\\d{4}")
                || request.trackingCode() == null || request.trackingCode().isBlank() || request.trackingCode().length() > 50)
            throw new jakarta.ws.rs.BadRequestException("Four card digits and a tracking code are required");
        payment.setType(PaymentType.CARD);
        posting.register(payment, request.bankAccountId());
        repository.save(payment);
        posting.complete(payment);
        return mapper.toDto(payment);
    }

    @Override
    public Optional<CardPaymentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public List<CardPaymentDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    public PageResult<CardPaymentDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    public Optional<CardPaymentDto> update(Long id, CardPaymentRequest request) {
        return repository.findById(id)
                .map(payment -> {
                    checkEditable(payment);
                    mapper.updateEntity(request, payment);
                    return mapper.toDto(payment);
                });
    }

    @Transactional
    @Override
    public Optional<CardPaymentDto> deleteById(Long id) {
        return repository.findById(id)
                .map(payment -> {
                    checkEditable(payment);
                    repository.delete(payment);
                    return mapper.toDto(payment);
                });
    }


    private void checkEditable(CardPayment payment) {
        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new PaymentNotEditableException(payment.getId(), payment.getStatus());
        }
    }
}
