package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;

/**
 * Signals that a payment can only be edited while pending.
 */

public class PaymentNotEditableException extends BusinessException {

    // Performs the payment not editable exception operation.
    public PaymentNotEditableException(Long paymentId, PaymentStatus status) {
        super("Payment " + paymentId + " is " + status + ": only a PENDING payment can be changed or deleted");
    }
}
