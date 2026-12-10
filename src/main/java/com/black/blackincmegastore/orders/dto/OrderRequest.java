package com.black.blackincmegastore.orders.dto;

import com.black.blackincmegastore.orders.dto.InvoicePaymentRequest;
import com.black.blackincmegastore.orders.dto.OrderItemRequest;
import com.black.blackincmegastore.orders.entity.enums.OrderType;
import com.black.blackincmegastore.orders.entity.enums.ShippingMethod;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record OrderRequest(

        @Valid
        @NotEmpty
        List<@NotNull OrderItemRequest> orderItems,

        @NotNull
        @Positive Long customerId,

        @NotNull
        ShippingMethod shippingMethod,

        @NotNull
        OrderType orderType,

        @DecimalMin("0.00") @Digits(integer = 13, fraction = 2) BigDecimal discount,
        @NotNull @Positive Long inventoryId,
        @Size(max = 300) String deliveryAddress,
        @Positive Long courierId,
        @Valid InvoicePaymentRequest payment) {}
