package com.black.blackincmegastore.organization.dto;

import com.black.blackincmegastore.organization.entity.enums.OrganizationStatus;

import java.time.LocalDate;
/**
 * Exposes organization details to API clients.
 */

public record OrganizationDto(
        Long id, // Organization identifier.
        String name, // Organization name.
        String registrationNumber, // Organization registration number.
        String email, // Organization contact email address.
        String website, // Optional organization website address.
        LocalDate establishmentDate, // Organization establishment date.
        OrganizationStatus status) {
}
