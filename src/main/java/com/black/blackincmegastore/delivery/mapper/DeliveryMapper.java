package com.black.blackincmegastore.delivery.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.delivery.dto.DeliveryDto;
import com.black.blackincmegastore.delivery.dto.DeliveryRequest;
import com.black.blackincmegastore.delivery.entity.Delivery;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/** Maps delivery entities and API models while keeping lifecycle fields server-controlled. */
@Mapper(config = MapStructConfig.class)
public interface DeliveryMapper extends BaseMapper<Delivery, DeliveryDto, DeliveryRequest> {
    /** Maps a delivery and its selected courier and order summary fields to a DTO. */
    @Mapping(source = "courier.id", target = "courierId")
    @Mapping(source = "courier.name", target = "courierName")
    @Mapping(source = "order.id", target = "orderId")
    @Mapping(source = "order.shippingMethod", target = "shippingMethod")
    @Mapping(source = "order.orderType", target = "orderType")
    DeliveryDto toDto(Delivery entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "sendDate", ignore = true)
    @Mapping(target = "receiveDate", ignore = true)
    @Mapping(target = "courier", ignore = true)
    Delivery toEntity(DeliveryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "sendDate", ignore = true)
    @Mapping(target = "receiveDate", ignore = true)
    @Mapping(target = "courier", ignore = true)
    void updateEntity(DeliveryRequest request, @MappingTarget Delivery entity);
}
    /** Maps client-editable request fields to a new delivery entity. */
    /** Updates only client-editable fields on an existing delivery. */
