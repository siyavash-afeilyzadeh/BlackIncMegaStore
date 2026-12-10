package com.black.blackincmegastore.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Carries validated role data submitted by API clients.
 */
public record RoleRequest(
        @NotBlank @Size(max = 50) String name // Unique role name.

) {}
