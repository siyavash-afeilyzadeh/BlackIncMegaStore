package com.black.blackincmegastore.core.exception;

/**
 * Represents an expected business-rule failure that can be translated into an
 * HTTP conflict response.
 */
public class BusinessException extends RuntimeException {

    // Creates a business exception with the specified message.
    public BusinessException(String message) {
        super(message);
    }
}
