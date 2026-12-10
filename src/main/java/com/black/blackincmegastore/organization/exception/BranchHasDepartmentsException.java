package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a branch cannot be deleted because it still has departments.
 */

public class BranchHasDepartmentsException extends BusinessException {

    // Creates an exception for a branch that still has departments.
    public BranchHasDepartmentsException(Long branchId) {
        super("Branch " + branchId + " still has departments");
    }
}
