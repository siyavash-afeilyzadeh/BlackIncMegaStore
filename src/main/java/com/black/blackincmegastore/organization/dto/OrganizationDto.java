package com.black.blackincmegastore.organization.dto;

import com.black.blackincmegastore.organization.entity.enums.OrganizationStatus;

import java.time.LocalDate;

public record OrganizationDto(
        Long id,
        String name,
        String registrationNumber,
        String email,
        String website,
        LocalDate establishmentDate,
        OrganizationStatus status) {
}
