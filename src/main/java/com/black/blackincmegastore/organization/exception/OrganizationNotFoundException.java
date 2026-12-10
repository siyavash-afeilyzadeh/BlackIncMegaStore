package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a requested organization does not exist.
 */

public class OrganizationNotFoundException extends BusinessException {

    // Creates an exception for the missing organization identifier.
    public OrganizationNotFoundException(Long organizationId) {
        super("Organization " + organizationId + " does not exist");
    }
}
