package com.black.blackincmegastore.orders.dto;

import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record InvoicePaymentRequest(
        @NotNull PaymentType type,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal amount,
        @Positive Long cashierId,
        @Positive Long bankAccountId,
        @Size(max = 4) String cardLastDigits,
        @Size(max = 50) String trackingCode,
        @Positive Long bankId,
        @Size(max = 20) String chequeNumber,
        LocalDate dueDate) {}
