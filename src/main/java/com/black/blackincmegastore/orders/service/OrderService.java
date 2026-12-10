package com.black.blackincmegastore.orders.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.orders.dto.OrderDto;
import com.black.blackincmegastore.orders.dto.OrderRequest;

import java.util.List;
import java.util.Optional;
/**
 * Defines business operations for orders and their lifecycle.
 */

public interface OrderService extends BaseService<OrderRequest, OrderDto>{
    // Returns orders belonging to the specified customer.
    List<OrderDto> findByCustomer(Long customerId);

    // Confirms a new order.
    Optional<OrderDto> confirm(Long id);

    // Cancels a new order and its delivery.
    Optional<OrderDto> cancel(Long id);

    // Ships a confirmed order whose shipping is pending.
    Optional<OrderDto> ship(Long id);

    // Confirms delivery for an order that has shipped.
    Optional<OrderDto> deliver(Long id);
}
