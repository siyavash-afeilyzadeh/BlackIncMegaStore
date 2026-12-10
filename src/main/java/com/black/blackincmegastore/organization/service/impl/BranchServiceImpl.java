package com.black.blackincmegastore.organization.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.organization.cache.CacheInvalidation;
import com.black.blackincmegastore.organization.dto.BranchDto;
import com.black.blackincmegastore.organization.dto.BranchRequest;
import com.black.blackincmegastore.organization.entity.Branch;
import com.black.blackincmegastore.organization.entity.Organization;
import com.black.blackincmegastore.organization.entity.enums.OrganizationStatus;
import com.black.blackincmegastore.organization.exception.BranchHasDepartmentsException;
import com.black.blackincmegastore.organization.exception.DuplicateBranchCodeException;
import com.black.blackincmegastore.organization.exception.InactiveOrganizationException;
import com.black.blackincmegastore.organization.exception.OrganizationNotFoundException;
import com.black.blackincmegastore.organization.mapper.BranchMapper;
import com.black.blackincmegastore.organization.repository.BranchRepository;
import com.black.blackincmegastore.organization.repository.DepartmentRepository;
import com.black.blackincmegastore.organization.repository.OrganizationRepository;
import com.black.blackincmegastore.organization.service.BranchService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

// BranchDto reads the lazy organization, so read methods run in a transaction too.
/**
 * Implements branch management and organization status validation.
 */
@ApplicationScoped
public class BranchServiceImpl implements BranchService {
    // Repository used to persist and query this resource.
    @Inject
    private BranchRepository repository;
    // Repository used to resolve organizations.
    @Inject
    private OrganizationRepository organizationRepository;
    // Repository used to resolve and count departments.
    @Inject
    private DepartmentRepository departmentRepository;
    // Mapper used to convert entities and DTOs.
    @Inject
    private BranchMapper mapper;
    // Event source used to invalidate related cached DTOs.
    @Inject
    private Event<CacheInvalidation> cacheInvalidations;

    @Transactional
    @Override
    // Creates a branch after checking its code and active organization.
    public BranchDto create(BranchRequest request) {
        checkBranchCodeIsFree(request, null);
        Organization organization = loadActiveOrganization(request.organizationId());
        Branch branch = mapper.toEntity(request);
        branch.setOrganization(organization);
        return mapper.toDto(repository.save(branch));
    }

    @Transactional
    @Override
    // Finds a branch by its identifier.
    public Optional<BranchDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Returns all active branches.
    public List<BranchDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    // Returns a page of active branches.
    public PageResult<BranchDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Returns branches belonging to the specified organization.
    public List<BranchDto> findByOrganization(Long organizationId) {
        return mapper.toDtoList(repository.findByOrganizationId(organizationId));
    }

    @Transactional
    @Override
    // Updates a branch and clears cached department DTOs.
    public Optional<BranchDto> update(Long id, BranchRequest request) {
        return repository.findById(id)
                .map(branch -> {
                    checkBranchCodeIsFree(request, id);
                    Organization organization = loadActiveOrganization(request.organizationId());
                    mapper.updateEntity(request, branch);
                    branch.setOrganization(organization);
                    cacheInvalidations.fire(new CacheInvalidation(CacheInvalidation.Region.ALL_DEPARTMENTS, null));
                    return mapper.toDto(branch);
                });
    }

    @Transactional
    @Override
    // Deletes the branch when it has no departments.
    public Optional<BranchDto> deleteById(Long id) {
        return repository.findById(id)
                .map(branch -> {
                    checkHasNoDepartments(id);
                    BranchDto dto = mapper.toDto(branch);
                    repository.delete(branch);
                    return dto;
                });
    }

    @Transactional
    @Override
    // Marks the branch as active.
    public Optional<BranchDto> activate(Long id) {
        return repository.findById(id)
                .map(branch -> {
                    branch.activate();
                    return mapper.toDto(branch);
                });
    }

    @Transactional
    @Override
    // Marks the branch as inactive.
    public Optional<BranchDto> deactivate(Long id) {
        return repository.findById(id)
                .map(branch -> {
                    branch.deactivate();
                    return mapper.toDto(branch);
                });
    }

    // Rejects a branch code already used by another active branch.
    private void checkBranchCodeIsFree(BranchRequest request, Long currentId) {
        repository.findByBranchCode(request.branchCode())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateBranchCodeException(request.branchCode());
                });
    }

    // Loads the organization and ensures it is active.
    private Organization loadActiveOrganization(Long organizationId) {
        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new OrganizationNotFoundException(organizationId));
        if (organization.getStatus() != OrganizationStatus.ACTIVE) {
            throw new InactiveOrganizationException(organizationId);
        }
        return organization;
    }

    // Rejects branch deletion while departments still reference it.
    private void checkHasNoDepartments(Long id) {
        if (departmentRepository.countByBranchId(id) > 0) {
            throw new BranchHasDepartmentsException(id);
        }
    }
}
