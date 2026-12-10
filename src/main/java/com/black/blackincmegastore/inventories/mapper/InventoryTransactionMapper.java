package com.black.blackincmegastore.inventories.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.inventories.dto.InventoryTransactionDto;
import com.black.blackincmegastore.inventories.dto.InventoryTransactionRequest;
import com.black.blackincmegastore.inventories.entity.InventoryTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Maps inventory transaction entities and requests to their DTO representation.
 */
@Mapper(config = MapStructConfig.class)
public interface InventoryTransactionMapper extends
        BaseMapper<InventoryTransaction,
                InventoryTransactionDto,
                InventoryTransactionRequest> {

    @Mapping(source = "inventoryItem.id", target = "itemId")
    @Mapping(source = "transactionType", target = "type")
    InventoryTransactionDto toDto(InventoryTransaction entity);

    @Mapping(target = "inventoryItem", ignore = true)
    @Mapping(source = "type", target = "transactionType")
    InventoryTransaction toEntity(InventoryTransactionRequest request);

    @Mapping(target = "inventoryItem", ignore = true)
    @Mapping(source = "type", target = "transactionType")
    void updateEntity(
            InventoryTransactionRequest request,
            @MappingTarget InventoryTransaction entity
    );
}
