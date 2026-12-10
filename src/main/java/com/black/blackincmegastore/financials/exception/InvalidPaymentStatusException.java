package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;

public class InvalidPaymentStatusException extends BusinessException {

    public InvalidPaymentStatusException(Long paymentId, PaymentStatus status) {
        super("Cheque " + paymentId + " is " + status + ": only a PENDING cheque can be cleared or bounced");
    }
}
