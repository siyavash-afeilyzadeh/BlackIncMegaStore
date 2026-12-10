package com.black.blackincmegastore.users.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.users.dto.UserDto;
import com.black.blackincmegastore.users.dto.UserRequest;
import com.black.blackincmegastore.users.entity.Role;
import com.black.blackincmegastore.users.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Maps user entities and requests to and from user DTOs.
 */
@Mapper(config = MapStructConfig.class)
public interface UserMapper extends BaseMapper<User, UserDto, UserRequest> {
    // Returns the role name for user DTO mapping.
    // Returns the role name for user DTO mapping.
    default String mapRoleToName(Role role){
        return role.getName();
    }


    @Override
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    // Maps a request to a new entity.
    User toEntity(UserRequest request);


    @Override
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "roles", ignore = true)
    // Applies request values to the existing entity.
    void updateEntity(UserRequest request, @MappingTarget User entity);
}
