package com.black.blackincmegastore.organization.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a branch code is already in use.
 */

public class DuplicateBranchCodeException extends BusinessException {

    // Creates an exception for a duplicate branch code.
    public DuplicateBranchCodeException(String branchCode) {
        super("A branch with code '" + branchCode + "' already exists");
    }
}
