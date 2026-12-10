package com.black.blackincmegastore.orders.dto;

import com.black.blackincmegastore.orders.entity.enums.OrderStatus;
import com.black.blackincmegastore.orders.entity.enums.OrderType;
import com.black.blackincmegastore.orders.entity.enums.ShippingMethod;
import com.black.blackincmegastore.orders.entity.enums.ShippingStatus;

import java.math.BigDecimal;
import java.util.List;
/**
 * Exposes order totals, status, customer, items, and delivery details.
 */

public record OrderDto (
        Long id, // Order identifier.

        List<OrderItemDto> orderItems, // Product lines in the order.

        Long customerId, // Customer identifier.

        String customerUsername, // Customer username.

        ShippingMethod shippingMethod, // Selected shipping method.

        ShippingStatus shippingStatus, // Current shipping status.

        BigDecimal total, // Total after discount.

        BigDecimal subtotal, // Total before discount.

        BigDecimal discount, // Applied discount.

        OrderType orderType, // Buy or sell order type.

        OrderStatus orderStatus, // Current business status.
        Long inventoryId, // Associated inventory identifier.
        String inventoryName, // Associated inventory name.
        BigDecimal paidAmount, // Amount already paid.
        BigDecimal pendingAmount, // Amount still pending.
        BigDecimal balance, // Remaining balance.
        Long deliveryId, // Associated delivery identifier.
        String trackingNumber, // Delivery tracking number.
        String deliveryAddress, // Delivery destination address.
        Long courierId, // Assigned courier identifier.
        boolean editable, // Whether the order can currently be edited.
        boolean cancellable) {}
