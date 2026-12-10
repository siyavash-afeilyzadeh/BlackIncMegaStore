package com.black.blackincmegastore.orders.dto;

import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
/**
 * Carries validated payment details for registering a payment against an order.
 */

public record InvoicePaymentRequest(
        @NotNull PaymentType type, // Payment type.
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal amount, // Payment amount.
        @Positive Long cashierId, // Cashier identifier for cash payments.
        @Positive Long bankAccountId, // Bank account identifier when required.
        @Size(max = 4) String cardLastDigits, // Last digits of the payment card.
        @Size(max = 50) String trackingCode, // Payment tracking code.
        @Positive Long bankId, // Bank identifier when required.
        @Size(max = 20) String chequeNumber, // Cheque number when applicable.
        LocalDate dueDate // Cheque due date when applicable.
) {}
