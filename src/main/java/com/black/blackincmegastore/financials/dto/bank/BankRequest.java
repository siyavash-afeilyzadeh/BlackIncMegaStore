package com.black.blackincmegastore.financials.dto.bank;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Carries validated bank details for creation or update.
 */
public record BankRequest(
        @NotBlank @Size(max = 100) String bankName, // The registered name of the bank.
        @NotBlank @Size(max = 20 // The unique code identifying the bank.
        ) String bankCode) {
}
