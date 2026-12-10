package com.black.blackincmegastore.orders.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.orders.dto.OrderItemDto;
import com.black.blackincmegastore.orders.dto.OrderItemRequest;
import com.black.blackincmegastore.orders.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
/**
 * Maps order item entities and requests to response DTOs.
 */

@Mapper(config = MapStructConfig.class)
public interface OrderItemMapper extends BaseMapper<OrderItem, OrderItemDto, OrderItemRequest> {

    @Override
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    // Maps an order entity to a response DTO.
    OrderItemDto toDto(OrderItem entity);

    @Override
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "unitPrice", ignore = true)
    // Maps a request to a new order entity.
    OrderItem toEntity(OrderItemRequest request);

    @Override
    @Mapping(target = "order", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "unitPrice", ignore = true)
    // Copies request values while leaving service-managed order state unchanged.
    void updateEntity(OrderItemRequest request, @MappingTarget OrderItem entity);
}
