package com.black.blackincmegastore.financials.dto.transaction;

import com.black.blackincmegastore.financials.entity.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Provides the API representation of a financial ledger transaction.
 */
public record TransactionDto(
        Long id, // The unique identifier of this financial record.
        Long bankAccountId, // The identifier of the settlement bank account.
        TransactionType type, // The payment method or transaction category.
        BigDecimal amount, // The monetary payment or transaction amount.
        String description, // The explanation recorded for the transaction.
        Long cashierId, // The identifier of the cashier cashbox.
        LocalDateTime createdAt, // The timestamp when this record was created.
        Long paymentId // The related payment identifier, when present.
        ) {
}
