package com.black.blackincmegastore.financials.dto.cashier;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Carries cashier identity and an optional opening balance.
 */
public record CashierRequest(
        @NotBlank @Size(max = 100) String cashierName, // The cashier display name.
        @NotBlank @Size(max = 20) String employeeCode, // The unique employee identifier.
        @PositiveOrZero @Digits(integer = 17, fraction = 2 // The optional starting cashbox balance.
        ) BigDecimal openingBalance) {
}
