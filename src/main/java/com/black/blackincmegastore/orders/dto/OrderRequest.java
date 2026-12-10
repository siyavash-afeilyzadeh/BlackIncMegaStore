package com.black.blackincmegastore.orders.dto;

import com.black.blackincmegastore.orders.entity.enums.OrderType;
import com.black.blackincmegastore.orders.entity.enums.ShippingMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;
/**
 * Carries validated customer, item, shipping, and discount data for an order.
 */

public record OrderRequest(

        @Valid
        @NotEmpty
        List<@NotNull OrderItemRequest> orderItems, // Nonempty list of order lines.

        @NotNull
        @Positive
        Long customerId, // Customer placing the order.

        @NotNull
        ShippingMethod shippingMethod, // Selected shipping method.

        @NotNull
        OrderType orderType, // Buy or sell order type.

        @DecimalMin("0.00")
        @Digits(integer = 13, fraction = 2)
        BigDecimal discount, // Optional discount applied to the subtotal.

        @Size(max = 300)
        String deliveryAddress, // Optional destination address, required for shipment methods that need it.

        @Positive
        Long courierId // Optional courier identifier.
) {
}
