package com.black.blackincmegastore.delivery.exception;

import com.black.blackincmegastore.core.exception.BusinessException;

/**
 * Thrown when a courier is still referenced by one or more delivery records.
 */
public class CourierInUseException extends BusinessException {

    /**
     * Creates an exception for a courier that cannot be deleted.
     *
     * @param courierId the identifier of the courier in use
     */
    // Creates an exception for a courier that is still referenced by deliveries.
    public CourierInUseException(Long courierId) {
        super("Courier with id " + courierId + " is assigned to a delivery and cannot be deleted");
    }
}
