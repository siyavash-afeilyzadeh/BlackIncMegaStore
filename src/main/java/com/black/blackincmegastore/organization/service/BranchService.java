package com.black.blackincmegastore.organization.service;

import com.black.blackincmegastore.core.service.BaseService;
import com.black.blackincmegastore.organization.dto.BranchDto;
import com.black.blackincmegastore.organization.dto.BranchRequest;

import java.util.List;
import java.util.Optional;

public interface BranchService extends BaseService<BranchRequest, BranchDto> {

    List<BranchDto> findByOrganization(Long organizationId);

    Optional<BranchDto> activate(Long id);

    Optional<BranchDto> deactivate(Long id);
}
