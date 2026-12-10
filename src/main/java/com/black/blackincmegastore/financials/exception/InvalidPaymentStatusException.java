package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;

/**
 * Signals that a cheque lifecycle action is invalid for its current status.
 */

public class InvalidPaymentStatusException extends BusinessException {

    // Performs the invalid payment status exception operation.
    public InvalidPaymentStatusException(Long paymentId, PaymentStatus status) {
        super("Cheque " + paymentId + " is " + status + ": only a PENDING cheque can be cleared or bounced");
    }
}
