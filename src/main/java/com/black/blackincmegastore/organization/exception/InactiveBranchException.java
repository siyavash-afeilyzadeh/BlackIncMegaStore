package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when an operation requires an active branch.
 */

public class InactiveBranchException extends BusinessException {

    // Creates an exception for an inactive branch.
    public InactiveBranchException(Long branchId) {
        super("Branch " + branchId + " is not active");
    }
}
