package com.black.blackincmegastore.organization.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.organization.cache.CacheInvalidation;
import com.black.blackincmegastore.organization.cache.RedisDtoCache;
import com.black.blackincmegastore.organization.dto.OrganizationDto;
import com.black.blackincmegastore.organization.dto.OrganizationRequest;
import com.black.blackincmegastore.organization.entity.Organization;
import com.black.blackincmegastore.organization.exception.DuplicateRegistrationNumberException;
import com.black.blackincmegastore.organization.exception.OrganizationHasBranchesException;
import com.black.blackincmegastore.organization.mapper.OrganizationMapper;
import com.black.blackincmegastore.organization.repository.BranchRepository;
import com.black.blackincmegastore.organization.repository.OrganizationRepository;
import com.black.blackincmegastore.organization.service.OrganizationService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;
/**
 * Implements organization management and branch integrity checks.
 */

@ApplicationScoped
public class OrganizationServiceImpl implements OrganizationService {
    // Repository used to persist and query organizations.
    @Inject
    private OrganizationRepository repository;
    // Repository used to resolve and count branches.
    @Inject
    private BranchRepository branchRepository;
    // Mapper used to convert organizations to and from DTOs.
    @Inject
    private OrganizationMapper mapper;
    // Redis cache used to read and write organization DTOs.
    @Inject
    private RedisDtoCache cache;
    // Event source used to invalidate related cached DTOs.
    @Inject
    private Event<CacheInvalidation> cacheInvalidations;

    @Transactional
    @Override
    // Creates an organization after checking its registration number.
    public OrganizationDto create(OrganizationRequest request) {
        checkRegistrationNumberIsFree(request, null);
        Organization organization = mapper.toEntity(request);
        return mapper.toDto(repository.save(organization));
    }

    @Override
    // Finds an organization DTO, using Redis outside transactions.
    public Optional<OrganizationDto> findById(Long id) {
        if (cache.inTransaction()) {
            return repository.findById(id).map(mapper::toDto);
        }
        Optional<OrganizationDto> cached = cache.get(CacheInvalidation.Region.ORGANIZATION, id, OrganizationDto.class);
        if (cached.isPresent()) {
            return cached;
        }
        Optional<OrganizationDto> result = repository.findById(id).map(mapper::toDto);
        result.ifPresent(dto -> cache.put(CacheInvalidation.Region.ORGANIZATION, id, dto));
        return result;
    }

    @Override
    // Returns all active organizations.
    public List<OrganizationDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Override
    // Returns a page of active organizations.
    public PageResult<OrganizationDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Updates an organization and invalidates its cached DTO.
    public Optional<OrganizationDto> update(Long id, OrganizationRequest request) {
        return repository.findById(id)
                .map(organization -> {
                    checkRegistrationNumberIsFree(request, id);
                    mapper.updateEntity(request, organization);
                    cacheInvalidations.fire(new CacheInvalidation(CacheInvalidation.Region.ORGANIZATION, id));
                    return mapper.toDto(organization);
                });
    }

    @Transactional
    @Override
    // Deletes the organization when it has no branches.
    public Optional<OrganizationDto> deleteById(Long id) {
        return repository.findById(id)
                .map(organization -> {
                    checkHasNoBranches(id);
                    repository.delete(organization);
                    cacheInvalidations.fire(new CacheInvalidation(CacheInvalidation.Region.ORGANIZATION, id));
                    return mapper.toDto(organization);
                });
    }

    @Transactional
    @Override
    // Marks the organization as active.
    public Optional<OrganizationDto> activate(Long id) {
        return repository.findById(id)
                .map(organization -> {
                    organization.activate();
                    cacheInvalidations.fire(new CacheInvalidation(CacheInvalidation.Region.ORGANIZATION, id));
                    return mapper.toDto(organization);
                });
    }

    @Transactional
    @Override
    // Marks the organization as inactive.
    public Optional<OrganizationDto> deactivate(Long id) {
        return repository.findById(id)
                .map(organization -> {
                    organization.deactivate();
                    cacheInvalidations.fire(new CacheInvalidation(CacheInvalidation.Region.ORGANIZATION, id));
                    return mapper.toDto(organization);
                });
    }

    // Rejects a registration number already used by another organization.
    private void checkRegistrationNumberIsFree(OrganizationRequest request, Long currentId) {
        repository.findByRegistrationNumber(request.registrationNumber())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateRegistrationNumberException(request.registrationNumber());
                });
    }

    // Rejects organization deletion while branches still reference it.
    private void checkHasNoBranches(Long id) {
        if (branchRepository.countByOrganizationId(id) > 0) {
            throw new OrganizationHasBranchesException(id);
        }
    }
}
