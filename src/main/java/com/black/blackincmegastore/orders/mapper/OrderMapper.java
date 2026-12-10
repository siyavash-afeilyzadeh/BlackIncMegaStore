package com.black.blackincmegastore.orders.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.orders.dto.OrderDto;
import com.black.blackincmegastore.orders.dto.OrderRequest;
import com.black.blackincmegastore.orders.entity.Order;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Maps order entities and requests to response DTOs.
 */
@Mapper(
        config = MapStructConfig.class,
        uses = OrderItemMapper.class,
        injectionStrategy = InjectionStrategy.CONSTRUCTOR
)
public interface OrderMapper extends BaseMapper<Order, OrderDto, OrderRequest> {

    @Override
    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "customerUsername", source = "customer.username")
    @Mapping(target = "subtotal", expression = "java(entity.getTotal().add(entity.getDiscount()))")
    @Mapping(target = "inventoryId", source = "inventory.id")
    @Mapping(target = "inventoryName", source = "inventory.name")
    @Mapping(target = "balance", expression = "java(entity.getTotal().subtract(entity.getPaidAmount()))")
    @Mapping(target = "deliveryId", source = "delivery.id")
    @Mapping(target = "trackingNumber", source = "delivery.trackingNumber")
    @Mapping(target = "deliveryAddress", source = "delivery.address")
    @Mapping(target = "courierId", source = "delivery.courier.id")
    // Maps an order entity to a response DTO.
    OrderDto toDto(Order entity);

    @Override
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "paymentId", ignore = true)
    @Mapping(target = "total", ignore = true)
    @Mapping(target = "discount", ignore = true)
    @Mapping(target = "orderStatus", ignore = true)
    @Mapping(target = "shippingStatus", ignore = true)
    @Mapping(target = "inventory", ignore = true)
    @Mapping(target = "stockApplied", ignore = true)
    @Mapping(target = "delivery", ignore = true)
    @Mapping(target = "paidAmount", ignore = true)
    @Mapping(target = "pendingAmount", ignore = true)
    // Maps a request to a new order entity.
    Order toEntity(OrderRequest request);

    @Override
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "orderItems", ignore = true)
    @Mapping(target = "paymentId", ignore = true)
    @Mapping(target = "total", ignore = true)
    @Mapping(target = "discount", ignore = true)
    @Mapping(target = "orderStatus", ignore = true)
    @Mapping(target = "shippingStatus", ignore = true)
    @Mapping(target = "inventory", ignore = true)
    @Mapping(target = "stockApplied", ignore = true)
    @Mapping(target = "delivery", ignore = true)
    @Mapping(target = "paidAmount", ignore = true)
    @Mapping(target = "pendingAmount", ignore = true)
    // Copies request values while leaving service-managed order state unchanged.
    void updateEntity(OrderRequest request, @MappingTarget Order entity);
}
