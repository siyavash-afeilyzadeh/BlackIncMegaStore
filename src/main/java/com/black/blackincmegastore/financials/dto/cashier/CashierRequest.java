package com.black.blackincmegastore.financials.dto.cashier;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CashierRequest(
        @NotBlank @Size(max = 100) String cashierName,
        @NotBlank @Size(max = 20) String employeeCode,
        @PositiveOrZero @Digits(integer = 17, fraction = 2) BigDecimal openingBalance) {
}
