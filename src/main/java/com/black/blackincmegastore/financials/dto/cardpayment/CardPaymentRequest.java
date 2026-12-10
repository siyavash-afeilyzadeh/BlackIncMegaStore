package com.black.blackincmegastore.financials.dto.cardpayment;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * Carries the invoice, amount, card, and settlement account for a card payment.
 */
public record CardPaymentRequest(
        @NotNull @Positive Long orderId, // The identifier of the associated invoice.
        @NotNull @Positive  BigDecimal amount, // The monetary payment or transaction amount.
        @NotBlank @Pattern(regexp = "\\d{4}", message = "must be exactly 4 digits") String cardLastDigits, // The last four digits of the payment card.
        @NotBlank @Size(max = 50) String trackingCode, // The payment gateway or terminal tracking code.
        @NotNull @Positive Long bankAccountId // The identifier of the settlement bank account.
        ) {
}
