package com.black.blackincmegastore.financials.entity.enums;
/**
 * Identifies the supported invoice payment method.
 */

public enum PaymentType {
    CASH, // The payment uses a cashier cashbox.
    CARD, // The payment uses a bank account and card details.
    CHEQUE // The payment uses a cheque and bank account.
}
