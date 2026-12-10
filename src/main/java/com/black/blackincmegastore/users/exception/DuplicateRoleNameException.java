package com.black.blackincmegastore.users.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Thrown when a role name is already assigned to another role.
 */
public class DuplicateRoleNameException extends BusinessException {
    // Creates an exception for the duplicate role name.
    public DuplicateRoleNameException(String roleName) {
        super("Role name already exists: "+ roleName);
    }
}
