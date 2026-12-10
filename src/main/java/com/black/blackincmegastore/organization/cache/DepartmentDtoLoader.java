package com.black.blackincmegastore.organization.cache;

import com.black.blackincmegastore.organization.dto.DepartmentDto;
import com.black.blackincmegastore.organization.mapper.DepartmentMapper;
import com.black.blackincmegastore.organization.repository.DepartmentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.Optional;

@ApplicationScoped
public class DepartmentDtoLoader {
    @Inject
    private DepartmentRepository repository;
    @Inject
    private DepartmentMapper mapper;

    @Transactional
    public Optional<DepartmentDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }
}
