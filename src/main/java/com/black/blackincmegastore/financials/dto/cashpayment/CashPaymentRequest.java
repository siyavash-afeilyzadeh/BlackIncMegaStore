package com.black.blackincmegastore.financials.dto.cashpayment;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Carries the invoice, amount, and cashier for a cash payment.
 */
public record CashPaymentRequest(
        @NotNull @Positive Long orderId, // The identifier of the associated invoice.
        @NotNull @Positive  BigDecimal amount, // The monetary payment or transaction amount.
        @NotNull @Positive Long cashierId // The identifier of the cashier cashbox.
        ) {
}
