package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when an operation requires an active organization.
 */

public class InactiveOrganizationException extends BusinessException {

    // Creates an exception for an inactive organization.
    public InactiveOrganizationException(Long organizationId) {
        super("Organization " + organizationId + " is not active");
    }
}
