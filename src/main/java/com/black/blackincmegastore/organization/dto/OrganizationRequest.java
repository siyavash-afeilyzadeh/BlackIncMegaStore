package com.black.blackincmegastore.organization.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
/**
 * Carries validated client data for creating or updating an organization.
 */

public record OrganizationRequest(
        @NotBlank @Size(max = 150) String name, // Organization name.
        @NotBlank @Size(max = 50) String registrationNumber, // Unique organization registration number.
        @NotBlank @Email @Size(max = 100) String email, // Organization contact email address.
        @Size(max = 100) String website, // Optional organization website address.
        @PastOrPresent LocalDate establishmentDate) {
}
