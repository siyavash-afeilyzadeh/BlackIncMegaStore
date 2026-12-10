package com.black.blackincmegastore.financials.dto.chequepayment;

import com.black.blackincmegastore.financials.entity.enums.PaymentDirection;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ChequePaymentDto(
        Long id,
        Long orderId,
        PaymentType type,
        BigDecimal amount,
        PaymentStatus status,
        LocalDateTime createdAt,
        Long bankId,
        String chequeNumber,
        LocalDate dueDate,
        Long bankAccountId,
        PaymentDirection direction,
        boolean posted) {
}
