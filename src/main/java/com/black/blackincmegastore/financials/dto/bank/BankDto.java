package com.black.blackincmegastore.financials.dto.bank;

/**
 * Provides the API representation of a bank.
 */
public record BankDto(
        Long id, // The unique identifier of this financial record.
        String bankName, // The registered name of the bank.
        String bankCode // The unique code identifying the bank.
        ) {
}
