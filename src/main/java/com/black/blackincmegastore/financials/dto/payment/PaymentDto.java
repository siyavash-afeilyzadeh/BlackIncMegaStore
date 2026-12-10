package com.black.blackincmegastore.financials.dto.payment;

import com.black.blackincmegastore.financials.entity.enums.PaymentDirection;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;


public record PaymentDto(
        Long id,
        Long orderId,
        PaymentType type,
        BigDecimal amount,
        PaymentStatus status,
        LocalDateTime createdAt,
        Long bankAccountId,
        PaymentDirection direction,
        boolean posted) {
}
