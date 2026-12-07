package com.black.blackincmegastore.delivery.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.delivery.dto.DeliveryDto;
import com.black.blackincmegastore.delivery.dto.DeliveryRequest;
import com.black.blackincmegastore.orders.entity.Order;

import java.util.List;
import java.util.Optional;

/** Defines delivery operations, including dispatch and receipt confirmation. */
public interface DeliveryService extends BaseService<DeliveryRequest, DeliveryDto> {
    /**
     * Dispatches a delivery that is ready to be sent.
     *
     * @param id delivery identifier
     * @return the updated delivery
     */
    DeliveryDto send(Long id);

    /**
     * Confirms receipt of a delivery that has already been sent.
     *
     * @param id delivery identifier
     * @return the updated delivery
     */
    DeliveryDto confirmDelivery(Long id);

    /** Finds deliveries assigned to the specified courier. */
    List<DeliveryDto> findByCourier(Long courierId);

    /** Finds a page of deliveries assigned to the specified courier. */
    PageResult<DeliveryDto> findByCourier(Long courierId, int page, int size);

    /** Finds an active delivery by its tracking number. */
    Optional<DeliveryDto> findByTrackingNumber(String number);

    /** Prepares or updates delivery details as part of order processing. */
    void prepareForOrder(Order order, String address, Long courierId);
}
