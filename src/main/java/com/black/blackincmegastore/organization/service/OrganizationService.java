package com.black.blackincmegastore.organization.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.organization.dto.OrganizationDto;
import com.black.blackincmegastore.organization.dto.OrganizationRequest;

import java.util.Optional;
/**
 * Defines business operations for organizations.
 */

public interface OrganizationService extends BaseService<OrganizationRequest, OrganizationDto> {

    // Activates the organization.
    Optional<OrganizationDto> activate(Long id);

    // Deactivates the organization.
    Optional<OrganizationDto> deactivate(Long id);
}
