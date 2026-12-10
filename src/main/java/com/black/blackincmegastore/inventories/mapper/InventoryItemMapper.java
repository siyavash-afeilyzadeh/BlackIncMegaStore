package com.black.blackincmegastore.inventories.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.inventories.dto.InventoryItemDto;
import com.black.blackincmegastore.inventories.dto.InventoryItemRequest;
import com.black.blackincmegastore.inventories.entity.InventoryItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;


/**
 * Maps inventory item entities and requests to their DTO representation.
 */
@Mapper(config = MapStructConfig.class)
public interface InventoryItemMapper extends BaseMapper<InventoryItem, InventoryItemDto,InventoryItemRequest > {

    @Mapping(source = "inventory.id", target = "inventoryId")
    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    InventoryItemDto toDto(InventoryItem entity);

    @Mapping(target = "inventory", ignore = true)
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "quantity", ignore = true)
    InventoryItem toEntity(InventoryItemRequest request);

    void updateEntity(InventoryItemRequest request, @MappingTarget InventoryItem entity);
}
