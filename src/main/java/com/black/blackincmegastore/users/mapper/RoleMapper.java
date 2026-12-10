package com.black.blackincmegastore.users.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.users.dto.RoleDto;
import com.black.blackincmegastore.users.dto.RoleRequest;
import com.black.blackincmegastore.users.entity.Role;
import org.mapstruct.Mapper;

/**
 * Maps role entities and requests to and from role DTOs.
 */
@Mapper(config = MapStructConfig.class)
public interface RoleMapper extends BaseMapper<Role, RoleDto, RoleRequest> {
}
