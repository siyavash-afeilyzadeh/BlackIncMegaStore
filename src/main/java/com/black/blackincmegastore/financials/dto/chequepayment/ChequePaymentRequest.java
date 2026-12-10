package com.black.blackincmegastore.financials.dto.chequepayment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Carries the invoice, amount, cheque details, bank, and settlement account.
 */
public record ChequePaymentRequest(
        @NotNull @Positive Long orderId, // The identifier of the associated invoice.
        @NotNull @Positive  BigDecimal amount, // The monetary payment or transaction amount.
        @NotNull @Positive Long bankId, // The identifier of the associated bank.
        @NotBlank @Size(max = 20) String chequeNumber, // The cheque number.
        @NotNull LocalDate dueDate, // The cheque due date.
        @NotNull @Positive Long bankAccountId // The identifier of the settlement bank account.
        ) {
}
