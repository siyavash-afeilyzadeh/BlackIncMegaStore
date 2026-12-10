package com.black.blackincmegastore.financials.dto.chequepayment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ChequePaymentRequest(
        @NotNull @Positive Long orderId,
        @NotNull @Positive  BigDecimal amount,
        @NotNull @Positive Long bankId,
        @NotBlank @Size(max = 20) String chequeNumber,
        @NotNull LocalDate dueDate,
        @NotNull @Positive Long bankAccountId) {
}
