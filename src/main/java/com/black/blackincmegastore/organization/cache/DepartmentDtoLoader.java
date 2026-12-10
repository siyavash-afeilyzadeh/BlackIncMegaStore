package com.black.blackincmegastore.organization.cache;

import com.black.blackincmegastore.organization.dto.DepartmentDto;
import com.black.blackincmegastore.organization.mapper.DepartmentMapper;
import com.black.blackincmegastore.organization.repository.DepartmentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Optional;
/**
 * Loads department DTOs from persistence when a cache lookup misses.
 */

@ApplicationScoped
public class DepartmentDtoLoader {
    // Repository used to query departments.
    @Inject
    private DepartmentRepository repository;
    // Mapper used to convert departments to DTOs.
    @Inject
    private DepartmentMapper mapper;

    @Transactional
    // Loads a department DTO from the repository.
    public Optional<DepartmentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }
}
