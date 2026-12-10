package com.black.blackincmegastore.inventories.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.inventories.dto.InventoryDto;
import com.black.blackincmegastore.inventories.dto.InventoryRequest;
import com.black.blackincmegastore.inventories.entity.Inventory;
import org.mapstruct.Mapper;

/**
 * Maps inventory entities and requests to their DTO representation.
 */
@Mapper(config = MapStructConfig.class)
public interface InventoryMapper extends BaseMapper<Inventory, InventoryDto, InventoryRequest> {
}
