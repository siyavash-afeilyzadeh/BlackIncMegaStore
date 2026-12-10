package com.black.blackincmegastore.organization.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.organization.dto.OrganizationDto;
import com.black.blackincmegastore.organization.dto.OrganizationRequest;
import com.black.blackincmegastore.organization.entity.Organization;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapStructConfig.class)
public interface OrganizationMapper extends BaseMapper<Organization, OrganizationDto, OrganizationRequest> {

    @Override
    @Mapping(target = "status", ignore = true)
    Organization toEntity(OrganizationRequest request);

    @Override
    @Mapping(target = "status", ignore = true)
    void updateEntity(OrganizationRequest request, @MappingTarget Organization entity);
}
