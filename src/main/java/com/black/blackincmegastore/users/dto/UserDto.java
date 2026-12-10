package com.black.blackincmegastore.users.dto;


import java.util.Set;

/**
 * Exposes user data returned to API clients.
 */
public record UserDto(
        Long id, // Persistent identifier of this record.
        String username, // Unique login name for the account.
        boolean enabled, // Whether the account is enabled; null keeps its current value.
        Set<String> roles // Names of roles assigned to the user.
) {}
