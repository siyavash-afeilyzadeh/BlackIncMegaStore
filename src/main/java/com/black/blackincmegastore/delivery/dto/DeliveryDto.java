package com.black.blackincmegastore.delivery.dto;

import com.black.blackincmegastore.delivery.entity.enums.DeliveryStatus;
import com.black.blackincmegastore.orders.entity.enums.OrderType;
import com.black.blackincmegastore.orders.entity.enums.ShippingMethod;
import java.time.LocalDateTime;

/** Read-only delivery details returned by the delivery API. */
public record DeliveryDto(
        Long id,                        // Delivery identifier
        String courierName,             // Assigned courier name
        String address,                 // Delivery address
        DeliveryStatus status,          // Current delivery status
        String trackingNumber,          // Unique delivery tracking number
        LocalDateTime sendDate,         // Date and time when the delivery was sent
        LocalDateTime receiveDate,      // Date and time when the delivery was received
        String deliveryNote,            // Additional delivery notes
        Long courierId,                 // Assigned courier identifier
        Long orderId,                   // Associated order identifier
        ShippingMethod shippingMethod,  // Order shipping method
        OrderType orderType             // Associated order type
) {
}
