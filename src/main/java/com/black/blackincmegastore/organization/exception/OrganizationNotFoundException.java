package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class OrganizationNotFoundException extends BusinessException {

    public OrganizationNotFoundException(Long organizationId) {
        super("Organization " + organizationId + " does not exist");
    }
}
