package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a requested branch does not exist.
 */

public class BranchNotFoundException extends BusinessException {

    // Creates an exception for the missing branch identifier.
    public BranchNotFoundException(Long branchId) {
        super("Branch " + branchId + " does not exist");
    }
}
