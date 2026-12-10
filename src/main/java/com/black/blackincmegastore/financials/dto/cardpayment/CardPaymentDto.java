package com.black.blackincmegastore.financials.dto.cardpayment;

import com.black.blackincmegastore.financials.entity.enums.PaymentDirection;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CardPaymentDto(
        Long id,
        Long orderId,
        PaymentType type,
        BigDecimal amount,
        PaymentStatus status,
        LocalDateTime createdAt,
        String cardLastDigits,
        String trackingCode,
        Long bankAccountId,
        PaymentDirection direction,
        boolean posted) {
}
