package com.black.blackincmegastore.financials.dto.cashier;

/**
 * Provides the API representation of a cashier cashbox.
 */
public record CashierDto(
        Long id, // The unique identifier of this financial record.
        String cashierName, // The cashier display name.
        String employeeCode, // The unique employee identifier.
        java.math.BigDecimal balance // The current account or cashbox balance.
        ) {
}
