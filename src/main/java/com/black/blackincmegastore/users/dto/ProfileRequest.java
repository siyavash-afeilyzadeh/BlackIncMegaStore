package com.black.blackincmegastore.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Carries validated profile data submitted by API clients.
 */
public record ProfileRequest(
        @NotBlank @Size(max = 30) String firstName, // User first name.
        @NotBlank @Size(max = 30) String lastName, // User last name.
        @Size(max = 12) String phoneNumber, // User contact phone number.
        @Past LocalDate birthDate, // User date of birth.
        @Size(max = 100) String address // User address.

){}
