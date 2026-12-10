package com.black.blackincmegastore.users.service.impl;

import com.black.blackincmegastore.core.dto.PageResult;
import com.black.blackincmegastore.core.security.BCryptPasswordHash;
import com.black.blackincmegastore.users.dto.ProfileDto;
import com.black.blackincmegastore.users.dto.ProfileRequest;
import com.black.blackincmegastore.users.dto.UserDto;
import com.black.blackincmegastore.users.dto.UserRequest;
import com.black.blackincmegastore.users.entity.Profile;
import com.black.blackincmegastore.users.entity.Role;
import com.black.blackincmegastore.users.entity.User;
import com.black.blackincmegastore.users.exception.DuplicateUsernameException;
import com.black.blackincmegastore.users.exception.RoleNotFoundException;
import com.black.blackincmegastore.users.mapper.ProfileMapper;
import com.black.blackincmegastore.users.mapper.UserMapper;
import com.black.blackincmegastore.users.repository.ProfileRepository;
import com.black.blackincmegastore.users.repository.RoleRepository;
import com.black.blackincmegastore.users.repository.UserRepository;
import com.black.blackincmegastore.users.service.UserService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Implements user account, role assignment, and profile operations.
 */
@ApplicationScoped
public class UserServiceImpl implements UserService {
    // Repository used to access users.
    @Inject
    private UserRepository repository;
    // Repository used to resolve assigned roles.
    @Inject
    private RoleRepository roleRepository;
    // Repository used to access user profiles.
    @Inject
    private ProfileRepository profileRepository;
    // Mapper used to convert users between entities and DTOs.
    @Inject
    private UserMapper mapper;
    // Mapper used to convert profiles between entities and DTOs.
    @Inject
    private ProfileMapper profileMapper;
    // Service used to hash account passwords.
    @Inject
    private BCryptPasswordHash passwordHash;

    @Transactional
    @Override
    // Creates a resource from the validated request and returns its representation.
    public UserDto create(UserRequest request) {
        checkUsernameIsFree(request, null);
        User user = mapper.toEntity(request);
        user.setPassword(hash(request.password()));
        assignRoles(user, request.roleIds());
        return mapper.toDto(repository.save(user));
    }

    @Transactional
    @Override
    // Looks up a resource by its persistent identifier.
    public Optional<UserDto> findById(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Returns all matching resources.
    public List<UserDto> findAll() {
        return mapper.toDtoList(repository.findAll());
    }

    @Transactional
    @Override
    // Returns all matching resources.
    public PageResult<UserDto> findAll(int page, int size) {
        return repository.findPage(page, size).map(mapper::toDto);
    }

    @Transactional
    @Override
    // Updates the resource with the supplied identifier and request data.
    public Optional<UserDto> update(Long id, UserRequest request) {
        return repository.findById(id)
                .map(user -> {
                    checkUsernameIsFree(request, id);
                    mapper.updateEntity(request, user);
                    user.setPassword(hash(request.password()));
                    assignRoles(user, request.roleIds());
                    return mapper.toDto(user);
                });
    }

    @Transactional
    @Override
    // Deletes the resource with the supplied identifier.
    public Optional<UserDto> deleteById(Long id) {
        return repository.findById(id)
                .map(user -> {
                    repository.delete(user);
                    return mapper.toDto(user);
                });
    }

    // Ensures the username is not used by another account.
    private void checkUsernameIsFree(UserRequest request, Long currentId) {
        repository.findByUsername(request.username())
                .filter(existing -> !existing.getId().equals(currentId))
                .ifPresent(existing -> {
                    throw new DuplicateUsernameException(request.username());
                });
    }

    // Replaces the user roles with the roles identified by the request.
    private void assignRoles(User user, Set<Long> roleIds) {
        user.getRoles().clear();
        if (roleIds == null) {
            return;
        }
        for (Long roleId : roleIds) {
            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new RoleNotFoundException(roleId));
            user.getRoles().add(role);
        }
    }

    // Hashes a plain-text password before it is stored.
    private String hash(String password) {
        return passwordHash.generate(password.toCharArray());
    }

    // Loads the roles identified by the supplied identifiers.
    private Set<Role> loadRoles( Set<Long> roleIds){
        if(roleIds == null || roleIds.isEmpty()){
            return new HashSet<>();
        }
        Set<Role> roles= new HashSet<>();
        for (Long roleId : roleIds) {
            Role role= roleRepository.findById(roleId)
                    .orElseThrow(()-> new RoleNotFoundException(roleId));
            roles.add(role);
        }
        return roles;
    }

    @Transactional
    @Override
    // Finds the profile associated with the specified user.
    public Optional<ProfileDto> findProfile(Long userId) {
        return profileRepository.findByUser(userId).map(profileMapper::toDto);
    }

    @Transactional
    @Override
    // Creates or updates the profile associated with the specified user.
    public Optional<ProfileDto> saveProfile(Long userId, ProfileRequest request) {
        return repository.findById(userId)
                .map(user -> {
                    Profile profile= profileRepository
                            .findByUser(userId)
                            .orElseGet(()-> {
                                Profile newProfile=new Profile();
                                newProfile.setUser(user);
                                return newProfile;
                            });
                    profileMapper.updateEntity(request, profile);

                    Profile savedProfile = profileRepository.save(profile);

                    return profileMapper.toDto(savedProfile);
                });
    }
}
