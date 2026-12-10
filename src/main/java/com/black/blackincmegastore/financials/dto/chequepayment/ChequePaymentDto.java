package com.black.blackincmegastore.financials.dto.chequepayment;

import com.black.blackincmegastore.financials.entity.enums.PaymentDirection;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Provides the API representation of a cheque payment.
 */
public record ChequePaymentDto(
        Long id, // The unique identifier of this financial record.
        Long orderId, // The identifier of the associated invoice.
        PaymentType type, // The payment method or transaction category.
        BigDecimal amount, // The monetary payment or transaction amount.
        PaymentStatus status, // The current payment lifecycle status.
        LocalDateTime createdAt, // The timestamp when this record was created.
        Long bankId, // The identifier of the associated bank.
        String chequeNumber, // The cheque number.
        LocalDate dueDate, // The cheque due date.
        Long bankAccountId, // The identifier of the settlement bank account.
        PaymentDirection direction, // Whether the payment is a receipt or payout.
        boolean posted // Whether the payment has changed a balance and ledger.
        ) {
}
