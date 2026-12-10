package com.black.blackincmegastore.users.dto;

/**
 * Exposes role data returned to API clients.
 */
public record RoleDto (
        Long id, // Persistent identifier of this record.
        String name // Unique role name.

){}
