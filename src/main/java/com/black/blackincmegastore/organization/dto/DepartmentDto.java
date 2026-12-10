package com.black.blackincmegastore.organization.dto;

import com.black.blackincmegastore.organization.entity.enums.DepartmentStatus;
/**
 * Exposes department details and its owning branch.
 */

public record DepartmentDto(
        Long id, // Department identifier.
        Long branchId, // Identifier of the owning branch.
        String branchName, // Name of the owning branch.
        String name, // Department name.
        String code, // Department code.
        String description, // Optional department description.
        DepartmentStatus status) {
}
