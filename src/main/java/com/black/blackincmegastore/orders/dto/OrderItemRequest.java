package com.black.blackincmegastore.orders.dto;


import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrderItemRequest (
        @NotNull @Positive Long productId,
        @NotNull @Positive Integer quantity,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal unitPrice) {}
