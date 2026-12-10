package com.black.blackincmegastore.users.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Thrown when a requested role does not exist.
 */
public class RoleNotFoundException extends BusinessException {

    // Creates an exception for the missing role identifier.
    public RoleNotFoundException(Long roleId) {
        super("Role " + roleId + " does not exist");
    }
}
