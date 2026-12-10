package com.black.blackincmegastore.financials.dto.cashier;

public record CashierDto(
        Long id,
        String cashierName,
        String employeeCode,
        java.math.BigDecimal balance) {
}
