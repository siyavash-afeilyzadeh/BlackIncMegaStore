package com.black.blackincmegastore.financials.dto.transaction;

import com.black.blackincmegastore.financials.entity.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;


/**
 * Carries validated details for a deposit or withdrawal.
 */
public record TransactionRequest(
        @NotNull TransactionType type, // The payment method or transaction category.
        @NotNull @Positive BigDecimal amount, // The monetary payment or transaction amount.
        @NotBlank @Size(max = 500) String description, // The explanation recorded for the transaction.
        @Positive Long cashierId, // The identifier of the cashier cashbox.
        @Positive Long bankAccountId // The identifier of the settlement bank account.
        ) {
}
