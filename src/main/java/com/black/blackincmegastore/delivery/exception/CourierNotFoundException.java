package com.black.blackincmegastore.delivery.exception;

import jakarta.ws.rs.NotFoundException;

/** Indicates that the requested active courier does not exist. */
public class CourierNotFoundException extends NotFoundException {
    /**
     * Creates a not-found exception for the specified courier.
     *
     * @param message identifier that could not be resolved
     */
    // Creates an exception for the missing courier identifier.
    public CourierNotFoundException(Long message) {
        super("Courier with id " + message + " does not exist");
    }
}
