package com.black.blackincmegastore.orders.dto;



import java.math.BigDecimal;
/**
 * Exposes a product line included in an order.
 */

public record OrderItemDto (
        Long id, // Order line identifier.

        Long productId, // Product identifier.

        String productName, // Product name.

        Integer quantity, // Number of units ordered.

        BigDecimal unitPrice){
}
