package com.black.blackincmegastore.users.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Thrown when a role cannot be deleted because users are assigned to it.
 */
public class RoleInUseException extends BusinessException {
    // Creates an exception for a role that is still assigned.
    public RoleInUseException(String roleName) {
        super("Cannot delete role because it is assigned to one or more users:  " + roleName);
    }
}
