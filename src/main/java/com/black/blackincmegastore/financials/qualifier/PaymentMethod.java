package com.black.blackincmegastore.financials.qualifier;

import com.black.blackincmegastore.financials.entity.enums.PaymentType;
import jakarta.inject.Qualifier;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Qualifier
@Retention(RUNTIME)
@Target({TYPE, FIELD, PARAMETER, METHOD})
public @interface PaymentMethod {
    PaymentType value();
}
