package com.black.blackincmegastore.users.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Thrown when a username is already assigned to another user.
 */
public class DuplicateUsernameException extends BusinessException {

    // Creates an exception for the duplicate username.
    public DuplicateUsernameException(String username) {
        super("The username '" + username + "' is already taken");
    }
}
