package com.black.blackincmegastore.orders.dto;

import com.black.blackincmegastore.orders.entity.enums.OrderStatus;
import com.black.blackincmegastore.orders.entity.enums.OrderType;
import com.black.blackincmegastore.orders.entity.enums.ShippingMethod;
import com.black.blackincmegastore.orders.entity.enums.ShippingStatus;

import java.math.BigDecimal;
import java.util.List;

public record OrderDto (
        Long id,

        List<OrderItemDto> orderItems,

        Long customerId,

        String customerUsername,

        ShippingMethod shippingMethod,

        ShippingStatus shippingStatus,

        BigDecimal total,

        BigDecimal subtotal,

        BigDecimal discount,

        OrderType orderType,

        OrderStatus orderStatus,
        Long inventoryId,
        String inventoryName,
        BigDecimal paidAmount,
        BigDecimal pendingAmount,
        BigDecimal balance,
        Long deliveryId,
        String trackingNumber,
        String deliveryAddress,
        Long courierId,
        boolean editable,
        boolean cancellable) {}
