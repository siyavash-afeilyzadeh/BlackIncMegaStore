package com.black.blackincmegastore.core.exception;

/**
 * Represents an expected business-rule failure that can be translated into an
 * HTTP conflict response.
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
