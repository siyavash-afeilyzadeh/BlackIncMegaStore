package com.black.blackincmegastore.users.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.users.dto.RoleDto;
import com.black.blackincmegastore.users.dto.RoleRequest;
import com.black.blackincmegastore.users.entity.Role;
import com.black.blackincmegastore.users.exception.DuplicateRoleNameException;
import com.black.blackincmegastore.users.exception.RoleInUseException;
import com.black.blackincmegastore.users.mapper.RoleMapper;
import com.black.blackincmegastore.users.repository.RoleRepository;
import com.black.blackincmegastore.users.repository.UserRepository;
import com.black.blackincmegastore.users.service.RoleService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implements role management and role assignment validation.
 */
@ApplicationScoped
public class RoleServiceImpl implements RoleService {

    // Repository used to access role records.
    @Inject
    private RoleRepository roleRepository;
    // Repository used to check whether a role is assigned to users.
    @Inject
    private UserRepository userRepository;
    // Mapper used to convert roles between entities and DTOs.
    @Inject
    private RoleMapper mapper;

    @Transactional
    @Override
    // Creates a resource from the validated request and returns its representation.
    public RoleDto create(RoleRequest request) {
        checkNameIsFree(request,null);
        Role role= mapper.toEntity(request);
        return mapper.toDto(roleRepository.save(role));
    }

    @Override
    // Looks up a resource by its persistent identifier.
    public Optional<RoleDto> findById(Long id) {
        return roleRepository.findById(id).map(mapper::toDto);
    }

    @Override
    // Returns all matching resources.
    public List<RoleDto> findAll() {
        return mapper.toDtoList(roleRepository.findAll());
    }

    @Override
    // Returns all matching resources.
    public PageResult<RoleDto> findAll(int page, int size) {
        return roleRepository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Updates the resource with the supplied identifier and request data.
    public Optional<RoleDto> update(Long id, RoleRequest request) {
        return roleRepository.findById(id)
                .map(role -> {
                    checkNameIsFree( request,id);
                    mapper.updateEntity(request,role);
                    return mapper.toDto(role);

                });
    }

    @Transactional
    @Override
    // Deletes the resource with the supplied identifier.
    public Optional<RoleDto> deleteById(Long id) {
        return roleRepository.findById(id)
                .map(role->{
                    checkNotInUse(id);
                    roleRepository.delete(role);
                    return mapper.toDto(role);
                });
    }

    // Ensures the role name is not used by another role.
    private void checkNameIsFree(RoleRequest request, Long currentId){
        roleRepository.findByName(request.name())
                .filter(existing->!existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateRoleNameException(request.name());
                });
    }

    // Ensures the role is not assigned to any users before deletion.
    private void checkNotInUse(Long id){
        if(userRepository.countByRole(id)>0){
            throw new RoleInUseException("cannot delete role because it is assignd to one or more users.");
        }
    }
}
