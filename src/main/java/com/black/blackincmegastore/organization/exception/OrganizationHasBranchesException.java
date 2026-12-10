package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when an organization cannot be deleted because it still has branches.
 */

public class OrganizationHasBranchesException extends BusinessException {

    // Creates an exception for an organization that still has branches.
    public OrganizationHasBranchesException(Long organizationId) {
        super("Organization " + organizationId + " still has branches");
    }
}
