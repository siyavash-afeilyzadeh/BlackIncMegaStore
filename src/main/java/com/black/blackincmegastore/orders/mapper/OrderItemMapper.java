package com.black.blackincmegastore.orders.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.orders.dto.OrderItemDto;
import com.black.blackincmegastore.orders.dto.OrderItemRequest;
import com.black.blackincmegastore.orders.entity.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(config = MapStructConfig.class)
public interface OrderItemMapper extends BaseMapper<OrderItem, OrderItemDto, OrderItemRequest> {
    @Override
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "productName", source = "product.name")
    OrderItemDto toDto(OrderItem entity);
}
