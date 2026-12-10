package com.black.blackincmegastore.financials.entity.enums;
/**
 * Defines the lifecycle state of an invoice payment.
 */

public enum PaymentStatus {
    PENDING, // The payment is awaiting settlement.
    COMPLETED, // The payment has been settled and posted.
    FAILED, // The payment did not settle.
    CANCELLED // The payment was cancelled.
}
