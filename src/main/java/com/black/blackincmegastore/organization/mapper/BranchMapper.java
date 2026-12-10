package com.black.blackincmegastore.organization.mapper;

import com.black.blackincmegastore.core.mapper.BaseMapper;
import com.black.blackincmegastore.core.mapper.MapStructConfig;
import com.black.blackincmegastore.organization.dto.BranchDto;
import com.black.blackincmegastore.organization.dto.BranchRequest;
import com.black.blackincmegastore.organization.entity.Branch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
/**
 * Maps branch entities and requests to response DTOs.
 */

@Mapper(config = MapStructConfig.class)
public interface BranchMapper extends BaseMapper<Branch, BranchDto, BranchRequest> {

    @Override
    @Mapping(target = "organizationId", source = "organization.id")
    @Mapping(target = "organizationName", source = "organization.name")
    // Maps a branch and its organization details to a response DTO.
    BranchDto toDto(Branch entity);

    @Override
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "status", ignore = true)
    // Maps request fields to a new branch; the service sets its organization and status.
    Branch toEntity(BranchRequest request);

    @Override
    @Mapping(target = "organization", ignore = true)
    @Mapping(target = "status", ignore = true)
    // Updates editable branch fields while leaving organization and status to the service.
    void updateEntity(BranchRequest request, @MappingTarget Branch entity);
}
