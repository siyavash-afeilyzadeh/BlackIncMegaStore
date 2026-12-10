package com.black.blackincmegastore.organization.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;
/**
 * Carries validated client data for creating or updating a branch.
 */

public record BranchRequest(
        @NotNull @Positive Long organizationId, // Identifier of the owning organization.
        @NotBlank @Size(max = 150) String name, // Branch name.
        @NotBlank @Size(max = 50) String branchCode, // Unique branch code.
        @Size(max = 20) String phoneNumber, // Optional branch phone number.
        @NotBlank @Email @Size(max = 100) String email, // Branch contact email address.
        @Size(max = 100) String website, // Optional branch website address.
        LocalDate openingDate, // Optional branch opening date.
        @NotBlank @Size(max = 150) String address) {
}
