package com.black.blackincmegastore.delivery.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.delivery.dto.CourierDto;
import com.black.blackincmegastore.delivery.dto.CourierRequest;
import com.black.blackincmegastore.delivery.entity.Courier;
import org.mapstruct.Mapper;

/** Maps between courier entities and their API request and response models. */
@Mapper(config = MapStructConfig.class)
public interface CourierMapper extends BaseMapper<Courier, CourierDto, CourierRequest> {
}
