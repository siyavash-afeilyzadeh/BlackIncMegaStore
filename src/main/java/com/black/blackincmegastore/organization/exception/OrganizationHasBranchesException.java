package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class OrganizationHasBranchesException extends BusinessException {

    public OrganizationHasBranchesException(Long organizationId) {
        super("Organization " + organizationId + " still has branches");
    }
}
