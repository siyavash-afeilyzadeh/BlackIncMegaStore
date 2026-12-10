package com.black.blackincmegastore.tickets.exception;

import com.black.blackincmegastore.core.exception.BusinessException;
/**
 * Thrown when a referenced user or sender does not exist.
 */

public class UserNotFoundException extends BusinessException {
    // Creates an exception for the specified missing user.
    public UserNotFoundException(Long userId) {
        this(userId, "User");
    }

    // Creates an exception for the specified missing user.
    public UserNotFoundException(Long id, String type) {
        super(type + " with id " + id + " not found");
    }
}
