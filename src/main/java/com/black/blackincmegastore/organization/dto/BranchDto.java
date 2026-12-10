package com.black.blackincmegastore.organization.dto;

import com.black.blackincmegastore.organization.entity.enums.BranchStatus;

import java.time.LocalDate;
/**
 * Exposes branch details and its owning organization.
 */

public record BranchDto(
        Long id, // Branch identifier.
        Long organizationId, // Identifier of the owning organization.
        String organizationName, // Name of the owning organization.
        String name, // Branch name.
        String branchCode, // Unique branch code.
        String phoneNumber, // Branch contact phone number.
        String email, // Branch contact email address.
        String website, // Branch website address.
        LocalDate openingDate, // Branch opening date.
        BranchStatus status, // Branch lifecycle status.
        String address) {
}
