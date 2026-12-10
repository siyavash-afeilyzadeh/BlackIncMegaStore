package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class InactiveBranchException extends BusinessException {

    public InactiveBranchException(Long branchId) {
        super("Branch " + branchId + " is not active");
    }
}
