package com.black.blackincmegastore.organization.dto;
/**
 * Exposes the user details needed for department membership.
 */

public record EmployeeDto(
        Long id, // User identifier.
        String username) {
}
