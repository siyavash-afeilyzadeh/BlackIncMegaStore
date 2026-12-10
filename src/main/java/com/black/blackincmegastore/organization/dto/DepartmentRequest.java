package com.black.blackincmegastore.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
/**
 * Carries validated client data for creating or updating a department.
 */

public record DepartmentRequest(
        @NotNull @Positive Long branchId, // Identifier of the owning branch.
        @NotBlank @Size(max = 150) String name, // Department name.
        @NotBlank @Size(max = 50) String code, // Department code, unique within its branch.
        @Size(max = 500) String description) {
}
