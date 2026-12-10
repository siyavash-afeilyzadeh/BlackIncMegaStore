package com.black.blackincmegastore.financials.dto.bankaccount;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;


/**
 * Carries the bank and owner details needed to create or update an account.
 */
public record BankAccountRequest(
        @NotNull @Positive Long bankId, // The identifier of the associated bank.
        @NotBlank @Size(max = 30) String accountNumber, // The unique account number.
        @NotBlank @Size(max = 100 // The name of the account owner.
        ) String ownerName) {
}
