package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class BranchHasDepartmentsException extends BusinessException {

    public BranchHasDepartmentsException(Long branchId) {
        super("Branch " + branchId + " still has departments");
    }
}
