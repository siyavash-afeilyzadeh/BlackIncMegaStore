package com.black.blackincmegastore.delivery.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Validated client data used to create or update a courier. */
public record CourierRequest(
        @NotBlank @Size(max = 50)
        String name,        // Courier name

        @NotBlank @Size(max = 15)
        String phone,       // Courier phone number

        @Email @Size(max = 254)
        String email,       // Optional courier email address

        @NotBlank @Size(max = 200)
        String vehicleType  // Courier vehicle type
) {
}
