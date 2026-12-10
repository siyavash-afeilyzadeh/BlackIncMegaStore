package com.black.blackincmegastore.financials.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
import com.black.blackincmegastore.financials.entity.enums.PaymentStatus;

public class PaymentNotEditableException extends BusinessException {

    public PaymentNotEditableException(Long paymentId, PaymentStatus status) {
        super("Payment " + paymentId + " is " + status + ": only a PENDING payment can be changed or deleted");
    }
}
