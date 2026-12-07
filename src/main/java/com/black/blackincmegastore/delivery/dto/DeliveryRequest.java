package com.black.blackincmegastore.delivery.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Validated client-controlled data used to create or update a delivery. */
public record DeliveryRequest(
        @NotBlank @Size(max = 300)
        String address,          // Delivery address

        @NotBlank @Size(max = 60)
        String trackingNumber,   // Delivery tracking number

        @Size(max = 500)
        String deliveryNote,     // Additional delivery notes

        @Positive
        Long courierId           // Assigned courier identifier; optional
) {
}
