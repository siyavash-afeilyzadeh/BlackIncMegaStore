package com.black.blackincmegastore.financials.entity.enums;
/**
 * Defines the direction of a manual financial transaction.
 */

public enum TransactionType {
    DEPOSIT, // Adds the transaction amount to the selected balance.
    WITHDRAW // Subtracts the transaction amount from the selected balance.
}
