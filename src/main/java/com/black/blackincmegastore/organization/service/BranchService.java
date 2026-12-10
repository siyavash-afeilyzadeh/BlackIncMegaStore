package com.black.blackincmegastore.organization.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.organization.dto.BranchDto;
import com.black.blackincmegastore.organization.dto.BranchRequest;

import java.util.List;
import java.util.Optional;
/**
 * Defines business operations for branches.
 */

public interface BranchService extends BaseService<BranchRequest, BranchDto> {

    // Returns branches belonging to the specified organization.
    List<BranchDto> findByOrganization(Long organizationId);

    // Activates the branch.
    Optional<BranchDto> activate(Long id);

    // Deactivates the branch.
    Optional<BranchDto> deactivate(Long id);
}
