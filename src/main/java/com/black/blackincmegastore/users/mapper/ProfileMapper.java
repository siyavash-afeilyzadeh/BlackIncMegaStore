package com.black.blackincmegastore.users.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.users.dto.ProfileDto;
import com.black.blackincmegastore.users.dto.ProfileRequest;
import com.black.blackincmegastore.users.entity.Profile;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Maps profile entities and requests to and from profile DTOs.
 */
@Mapper(config = MapStructConfig.class)
public interface ProfileMapper extends BaseMapper<Profile, ProfileDto, ProfileRequest> {

    @Override
    @Mapping(source = "user.id" , target = "userId")
    // Maps an entity to its response DTO.
    ProfileDto toDto(Profile entity);

    @Override
    @Mapping(target = "user", ignore = true)
    Profile toEntity(ProfileRequest request);

    @Override
    @Mapping(target = "user", ignore = true)
    void updateEntity(ProfileRequest request, @MappingTarget Profile entity);
}
