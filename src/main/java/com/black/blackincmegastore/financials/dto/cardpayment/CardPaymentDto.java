package com.black.blackincmegastore.financials.dto.cardpayment;

import com.black.blackincmegastore.financials.entity.enums.PaymentDirection;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;
import com.black.blackincmegastore.financials.entity.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Provides the API representation of a card payment.
 */
public record CardPaymentDto(
        Long id, // The unique identifier of this financial record.
        Long orderId, // The identifier of the associated invoice.
        PaymentType type, // The payment method or transaction category.
        BigDecimal amount, // The monetary payment or transaction amount.
        PaymentStatus status, // The current payment lifecycle status.
        LocalDateTime createdAt, // The timestamp when this record was created.
        String cardLastDigits, // The last four digits of the payment card.
        String trackingCode, // The payment gateway or terminal tracking code.
        Long bankAccountId, // The identifier of the settlement bank account.
        PaymentDirection direction, // Whether the payment is a receipt or payout.
        boolean posted // Whether the payment has changed a balance and ledger.
        ) {
}
