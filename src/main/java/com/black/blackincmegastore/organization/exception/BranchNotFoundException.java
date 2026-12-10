package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class BranchNotFoundException extends BusinessException {

    public BranchNotFoundException(Long branchId) {
        super("Branch " + branchId + " does not exist");
    }
}
