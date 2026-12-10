package com.black.blackincmegastore.financials.dto.payment;

import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Carries the common invoice and amount details for a payment.
 */
public record PaymentRequest(
        @NotNull @Positive Long orderId, // The identifier of the associated invoice.
        @NotNull @Positive BigDecimal amount, // The monetary payment or transaction amount.
        @NotNull PaymentType type // The payment method or transaction category.
        ) {
}
