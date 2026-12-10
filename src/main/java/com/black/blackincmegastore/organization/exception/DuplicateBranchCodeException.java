package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

public class DuplicateBranchCodeException extends BusinessException {

    public DuplicateBranchCodeException(String branchCode) {
        super("A branch with code '" + branchCode + "' already exists");
    }
}
