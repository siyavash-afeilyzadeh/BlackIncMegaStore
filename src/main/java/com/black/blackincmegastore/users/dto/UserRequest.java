package com.black.blackincmegastore.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Set;

/**
 * Carries validated user data submitted by API clients.
 */
public record UserRequest(
        @NotBlank @Size(max = 60) String username, // Unique login name for the account.
        @NotBlank @Size(min = 8, max = 72) String password, // Plain-text password; hash it before storage.
        Boolean enabled, // Whether the account is enabled; null keeps its current value.
        Set<Long> roleIds // Identifiers of roles to assign to the user.
) {}
