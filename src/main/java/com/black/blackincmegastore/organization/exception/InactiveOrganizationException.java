package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class InactiveOrganizationException extends BusinessException {

    public InactiveOrganizationException(Long organizationId) {
        super("Organization " + organizationId + " is not active");
    }
}
