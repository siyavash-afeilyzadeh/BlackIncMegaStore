package com.black.blackincmegastore.financials.dto.bankaccount;

import java.math.BigDecimal;

/**
 * Provides the API representation of a bank account.
 */
public record BankAccountDto(
        Long id, // The unique identifier of this financial record.
        Long bankId, // The identifier of the associated bank.
        String bankName, // The registered name of the bank.
        String accountNumber, // The unique account number.
        String ownerName, // The name of the account owner.
        BigDecimal balance // The current account or cashbox balance.
        ) {
}
