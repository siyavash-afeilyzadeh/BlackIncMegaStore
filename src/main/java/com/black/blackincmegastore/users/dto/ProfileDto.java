package com.black.blackincmegastore.users.dto;

import java.time.LocalDate;

/**
 * Exposes profile data returned to API clients.
 */
public record ProfileDto(
        Long id, // Persistent identifier of this record.
        Long userId, // Identifier of the user who owns this profile.
        String firstName, // User first name.
        String lastName, // User last name.
        String phoneNumber, // User contact phone number.
        LocalDate birthDate, // User date of birth.
        String address // User address.

) {}
