package com.black.blackincmegastore.organization.dto;

import com.black.blackincmegastore.organization.entity.enums.BranchStatus;

import java.time.LocalDate;

public record BranchDto(
        Long id,
        Long organizationId,
        String organizationName,
        String name,
        String branchCode,
        String phoneNumber,
        String email,
        String website,
        LocalDate openingDate,
        BranchStatus status,
        String address) {
}
