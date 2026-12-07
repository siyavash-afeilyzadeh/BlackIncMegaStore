package com.black.blackincmegastore.delivery.dto;

/** Read-only courier details returned by the delivery API. */
public record CourierDto(
        Long id,             // Courier identifier
        String name,         // Courier name
        String phone,        // Courier phone number
        String email,        // Courier email address
        String vehicleType   // Courier vehicle type
) {
}
