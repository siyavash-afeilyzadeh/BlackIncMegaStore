package com.black.blackincmegastore.organization.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.organization.dto.OrganizationDto;
import com.black.blackincmegastore.organization.dto.OrganizationRequest;

import java.util.Optional;

public interface OrganizationService extends BaseService<OrganizationRequest, OrganizationDto> {

    Optional<OrganizationDto> activate(Long id);

    Optional<OrganizationDto> deactivate(Long id);
}
